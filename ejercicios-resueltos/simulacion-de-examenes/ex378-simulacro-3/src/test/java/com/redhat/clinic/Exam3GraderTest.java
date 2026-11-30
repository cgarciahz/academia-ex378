package com.redhat.clinic;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.time.Duration;

import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;
import io.smallrye.reactive.messaging.memory.InMemorySource;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Exam3GraderTest {

    @Inject
    @Any
    InMemoryConnector connector;

    @Test
    @Order(1)
    public void test01ConfigOpenApiAndOtel() {
        given()
            .when().get("/q/openapi")
            .then()
                .statusCode(200)
                .body(containsString("EX378 Clinic Triage API"))
                .body(containsString("3.0.0"))
                .body(containsString("Invalid severity level"));

        var config = ConfigProvider.getConfig();
        assertEquals("clinic-triage-service",
            config.getOptionalValue("quarkus.otel.service.name", String.class).orElse(""));
        assertEquals("http://localhost:8081/mock-lab",
            config.getOptionalValue("quarkus.rest-client.lab-api.url", String.class).orElse(""));

        String logFormat = config.getOptionalValue("quarkus.log.console.format", String.class).orElse("");
        assertTrue(logFormat.contains("%X{traceId}") && logFormat.contains("%X{spanId}"),
            "quarkus.log.console.format must include %X{traceId} and %X{spanId}");
    }

    @Test
    @Order(2)
    public void test02PanacheActiveRecordFilterSortAndPagination() {
        given()
            .when().get("/patients")
            .then()
                .statusCode(200)
                .body("size()", equalTo(5));

        // North wing + severity >= 4 -> PAT-001 (sev 5) THEN PAT-003 (sev 4)
        given()
            .queryParam("wing", "North")
            .queryParam("minSeverity", "4")
            .when().get("/patients/filter")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].recordCode", equalTo("PAT-001"))
                .body("[1].recordCode", equalTo("PAT-003"));

        // Paginated ADMITTED: page 0 (PAT-001, PAT-002), page 1 (PAT-003, PAT-005)
        given()
            .queryParam("status", "ADMITTED")
            .queryParam("page", "0")
            .queryParam("size", "2")
            .when().get("/patients/paged")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].recordCode", equalTo("PAT-001"))
                .body("[1].recordCode", equalTo("PAT-002"));

        given()
            .queryParam("status", "ADMITTED")
            .queryParam("page", "1")
            .queryParam("size", "2")
            .when().get("/patients/paged")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].recordCode", equalTo("PAT-003"))
                .body("[1].recordCode", equalTo("PAT-005"));
    }

    @Test
    @Order(3)
    public void test03JwtLoginSecurityContextAndObjectClaims() {
        given()
            .when().get("/patients/staff-profile")
            .then()
                .statusCode(401);

        String nurseToken = given()
            .queryParam("username", "nurse.elena")
            .queryParam("role", "Nurse")
            .when().post("/auth/login")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(nurseToken)
            .when().get("/patients/staff-profile")
            .then()
                .statusCode(200)
                .body("staff", equalTo("nurse.elena"))
                .body("isDoctor", equalTo(false))
                .body("shift", equalTo("NIGHT"))
                .body("badgeLevel", equalTo(2))
                .body("wing", equalTo("North"))
                .body("hospital", equalTo("Central-Clinic"));

        String doctorToken = given()
            .queryParam("username", "dr.carlos")
            .queryParam("role", "Doctor")
            .when().post("/auth/login")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(doctorToken)
            .when().get("/patients/staff-profile")
            .then()
                .statusCode(200)
                .body("staff", equalTo("dr.carlos"))
                .body("isDoctor", equalTo(true))
                .body("badgeLevel", equalTo(5));
    }

    @Test
    @Order(4)
    public void test04JwtRbacDenyAllAndConfigValidation() {
        String invalidPatient = """
            {
              "recordCode": "PAT-999",
              "fullName": "Bad Severity",
              "severity": 9,
              "status": "ADMITTED"
            }
            """;

        String validPatient = """
            {
              "recordCode": "PAT-100",
              "fullName": "Elena Vega",
              "severity": 3,
              "status": "ADMITTED"
            }
            """;

        String nurseToken = given()
            .queryParam("username", "nurse.elena")
            .queryParam("role", "Nurse")
            .when().post("/auth/login")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(nurseToken)
            .contentType(ContentType.JSON)
            .body(validPatient)
            .when().post("/patients")
            .then()
                .statusCode(403);

        String doctorToken = given()
            .queryParam("username", "dr.carlos")
            .queryParam("role", "Doctor")
            .when().post("/auth/login")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(doctorToken)
            .contentType(ContentType.JSON)
            .body(invalidPatient)
            .when().post("/patients")
            .then()
                .statusCode(400);

        given()
            .auth().oauth2(doctorToken)
            .contentType(ContentType.JSON)
            .body(validPatient)
            .when().post("/patients")
            .then()
                .statusCode(201)
                .body("recordCode", equalTo("PAT-100"));
    }

    @Test
    @Order(5)
    public void test05RestClientRetrySuccess() {
        given()
            .when().post("/patients/PAT-FLAKY/lab")
            .then()
                .statusCode(200)
                .body(equalTo("PAT-FLAKY:NORMAL"));
    }

    @Test
    @Order(6)
    public void test06FaultToleranceFallbackAndCircuitBreaker() throws NoSuchMethodException {
        given()
            .when().post("/patients/PAT-DOWN/lab")
            .then()
                .statusCode(200)
                .body(equalTo("PAT-DOWN:LAB_DEFERRED"));

        Method method = LabService.class.getDeclaredMethod("runAnalysis", String.class);
        assertNotNull(method.getAnnotation(CircuitBreaker.class),
            "runAnalysis() must be annotated with @CircuitBreaker");
    }

    @Test
    @Order(7)
    public void test07MicrometerCounterGaugeAndTimer() {
        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("lab_samples_count_total"))
                .body(containsString("lab_samples_gauge 1.0"))
                .body(containsString("lab_analysis_timer_seconds_count"));
    }

    @Test
    @Order(8)
    public void test08OtelSpanAnnotations() throws NoSuchMethodException {
        Method method = LabService.class.getDeclaredMethod("runAnalysis", String.class);
        WithSpan withSpan = method.getAnnotation(WithSpan.class);
        assertNotNull(withSpan, "runAnalysis() must have @WithSpan");
        assertEquals("lab-analysis-span", withSpan.value());

        Parameter param = method.getParameters()[0];
        SpanAttribute attr = param.getAnnotation(SpanAttribute.class);
        assertNotNull(attr, "recordCode parameter must have @SpanAttribute");
        assertEquals("record.code", attr.value());
    }

    @Test
    @Order(9)
    public void test09FourChannelsAndPanacheBulkUpdate() {
        InMemorySource<String> intakeSource = connector.source("triage-intake");
        InMemorySink<String> prioritySink = connector.sink("triage-priority");
        prioritySink.clear();

        intakeSource.send("CASE-77");
        awaitMessages(prioritySink, 1);
        assertEquals("PRIORITY:CASE-77", prioritySink.received().get(0).getPayload());

        InMemorySource<String> dischargeSource = connector.source("patient-discharges");
        InMemorySink<String> auditSink = connector.sink("discharge-audit");
        auditSink.clear();

        dischargeSource.send("PAT-001");
        awaitMessages(auditSink, 1);
        assertEquals("DISCHARGED:PAT-001", auditSink.received().get(0).getPayload());

        given()
            .when().get("/patients")
            .then()
                .statusCode(200)
                .body("find { it.recordCode == 'PAT-001' }.status", equalTo("DISCHARGED"));
    }

    @Test
    @Order(10)
    public void test10LivenessAndReadinessHealth() {
        given()
            .when().get("/q/health/live")
            .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("checks.name", hasItem("Clinic Service Alive"));

        given()
            .when().get("/q/health/ready")
            .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("checks.name", hasItem("Clinic DB Ready"))
                .body("checks.find { it.name == 'Clinic DB Ready' }.data.criticalAdmitted", notNullValue());
    }

    private void awaitMessages(InMemorySink<?> sink, int expectedCount) {
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(5).toMillis();
        while (sink.received().size() < expectedCount && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        assertFalse(sink.received().size() < expectedCount, "Timed out waiting for message on sink");
    }
}
