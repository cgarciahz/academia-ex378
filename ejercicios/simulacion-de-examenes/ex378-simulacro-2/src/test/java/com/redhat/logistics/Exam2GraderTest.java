package com.redhat.logistics;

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
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Exam2GraderTest {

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
                .body(containsString("EX378 Logistics Exam API"))
                .body(containsString("2.0.0"))
                .body(containsString("Weight exceeds max allowed"));

        var config = ConfigProvider.getConfig();
        assertEquals("logistics-core",
            config.getOptionalValue("quarkus.otel.service.name", String.class).orElse(""));
        assertEquals("http://localhost:8081/mock-customs",
            config.getOptionalValue("quarkus.rest-client.customs-api.url", String.class).orElse(""));

        String logFormat = config.getOptionalValue("quarkus.log.console.format", String.class).orElse("");
        assertTrue(logFormat.contains("%X{traceId}") && logFormat.contains("%X{spanId}"),
            "quarkus.log.console.format must include %X{traceId} and %X{spanId}");
    }

    @Test
    @Order(2)
    public void test02PanacheRepositoryFilterSortAndPagination() {
        given()
            .when().get("/shipments")
            .then()
                .statusCode(200)
                .body("size()", equalTo(5));

        // Filter Mexico + weight >= 100 -> TRK-003 (310.0) THEN TRK-001 (120.5)
        given()
            .queryParam("country", "Mexico")
            .queryParam("minWeight", "100")
            .when().get("/shipments/filter")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].trackingCode", equalTo("TRK-003"))
                .body("[1].trackingCode", equalTo("TRK-001"));

        // Paginated PENDING: page 0 (TRK-001, TRK-002), page 1 (TRK-003, TRK-005)
        given()
            .queryParam("status", "PENDING")
            .queryParam("page", "0")
            .queryParam("size", "2")
            .when().get("/shipments/paged")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].trackingCode", equalTo("TRK-001"))
                .body("[1].trackingCode", equalTo("TRK-002"));

        given()
            .queryParam("status", "PENDING")
            .queryParam("page", "1")
            .queryParam("size", "2")
            .when().get("/shipments/paged")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].trackingCode", equalTo("TRK-003"))
                .body("[1].trackingCode", equalTo("TRK-005"));
    }

    @Test
    @Order(3)
    public void test03JwtTokenIssueSecurityContextAndObjectClaims() {
        given()
            .when().get("/shipments/me")
            .then()
                .statusCode(401);

        String dispatcherToken = given()
            .queryParam("username", "disp1")
            .queryParam("role", "Dispatcher")
            .when().post("/tokens/issue")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(dispatcherToken)
            .when().get("/shipments/me")
            .then()
                .statusCode(200)
                .body("user", equalTo("disp1"))
                .body("isSupervisor", equalTo(false))
                .body("hub", equalTo("HUB-01"))
                .body("canApprove", equalTo(false))
                .body("maxLimit", equalTo(1000))
                .body("region", equalTo("LATAM"));

        String supervisorToken = given()
            .queryParam("username", "carlos")
            .queryParam("role", "Supervisor")
            .when().post("/tokens/issue")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(supervisorToken)
            .when().get("/shipments/me")
            .then()
                .statusCode(200)
                .body("user", equalTo("carlos"))
                .body("isSupervisor", equalTo(true))
                .body("canApprove", equalTo(true));
    }

    @Test
    @Order(4)
    public void test04JwtRbacDenyAllAndConfigMaxWeight() {
        String heavyShipment = """
            {
              "trackingCode": "TRK-999",
              "status": "PENDING",
              "priority": "HIGH",
              "weight": 600.0
            }
            """;

        String validShipment = """
            {
              "trackingCode": "TRK-100",
              "status": "PENDING",
              "priority": "NORMAL",
              "weight": 150.0
            }
            """;

        String dispatcherToken = given()
            .queryParam("username", "disp1")
            .queryParam("role", "Dispatcher")
            .when().post("/tokens/issue")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(dispatcherToken)
            .contentType(ContentType.JSON)
            .body(validShipment)
            .when().post("/shipments")
            .then()
                .statusCode(403);

        String supervisorToken = given()
            .queryParam("username", "carlos")
            .queryParam("role", "Supervisor")
            .when().post("/tokens/issue")
            .then().statusCode(200).extract().asString();

        // Exceeds logistics.max-weight (500.0) -> 400
        given()
            .auth().oauth2(supervisorToken)
            .contentType(ContentType.JSON)
            .body(heavyShipment)
            .when().post("/shipments")
            .then()
                .statusCode(400);

        // Valid -> 201
        given()
            .auth().oauth2(supervisorToken)
            .contentType(ContentType.JSON)
            .body(validShipment)
            .when().post("/shipments")
            .then()
                .statusCode(201)
                .body("trackingCode", equalTo("TRK-100"));
    }

    @Test
    @Order(5)
    public void test05RestClientRetrySuccess() {
        // Fails on attempt 1 (500), succeeds on attempt 2 via @Retry
        given()
            .when().post("/shipments/TRK-FLAKY/clear")
            .then()
                .statusCode(200)
                .body(equalTo("TRK-FLAKY:CLEARED"));
    }

    @Test
    @Order(6)
    public void test06FaultToleranceFallback() {
        given()
            .when().post("/shipments/TRK-DOWN/clear")
            .then()
                .statusCode(200)
                .body(equalTo("TRK-DOWN:MANUAL_REVIEW"));
    }

    @Test
    @Order(7)
    public void test07MicrometerCounterGaugeAndTimer() {
        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("customs_cleared_count_total"))
                .body(containsString("customs_cleared_gauge 1.0"))
                .body(containsString("customs_clearance_timer_seconds_count"));
    }

    @Test
    @Order(8)
    public void test08OtelSpanAnnotations() throws NoSuchMethodException {
        Method method = CustomsService.class.getDeclaredMethod("clearShipment", String.class);
        WithSpan withSpan = method.getAnnotation(WithSpan.class);
        assertNotNull(withSpan, "clearShipment() must be annotated with @WithSpan");
        assertEquals("customs-clearance-span", withSpan.value());

        Parameter param = method.getParameters()[0];
        SpanAttribute attr = param.getAnnotation(SpanAttribute.class);
        assertNotNull(attr, "trackingCode parameter must be annotated with @SpanAttribute");
        assertEquals("tracking.code", attr.value());
    }

    @Test
    @Order(9)
    public void test09FourChannelsReactiveMessaging() {
        InMemorySource<String> orderSource = connector.source("incoming-orders");
        InMemorySink<String> validatedSink = connector.sink("validated-orders");
        validatedSink.clear();

        orderSource.send("ORD-100");
        awaitMessages(validatedSink, 1);
        assertEquals("VALIDATED:ORD-100", validatedSink.received().get(0).getPayload());

        InMemorySource<String> updateSource = connector.source("shipment-updates");
        InMemorySink<String> auditSink = connector.sink("dispatch-audit");
        auditSink.clear();

        updateSource.send("TRK-001");
        awaitMessages(auditSink, 1);
        assertEquals("DELIVERED:TRK-001", auditSink.received().get(0).getPayload());

        given()
            .when().get("/shipments")
            .then()
                .statusCode(200)
                .body("find { it.trackingCode == 'TRK-001' }.status", equalTo("DELIVERED"));
    }

    @Test
    @Order(10)
    public void test10LivenessAndReadinessHealth() {
        given()
            .when().get("/q/health/live")
            .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("checks.name", hasItem("Logistics Service Alive"));

        given()
            .when().get("/q/health/ready")
            .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("checks.name", hasItem("Logistics DB Ready"))
                .body("checks.find { it.name == 'Logistics DB Ready' }.data.pendingUrgent", notNullValue());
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
