package com.redhat.exam;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
public class ExamEvaluationTest {

    @Inject
    @Any
    InMemoryConnector connector;

    @Test
    @Order(1)
    public void testConfigOpenApiAndOtel() {
        given()
            .when().get("/q/openapi")
            .then()
                .statusCode(200)
                .body(containsString("EX378 Exam API"));

        var config = ConfigProvider.getConfig();
        assertEquals("ex378-exam-app",
            config.getOptionalValue("quarkus.otel.service.name", String.class).orElse(""));
        assertEquals("http://localhost:8081/mock-weather",
            config.getOptionalValue("quarkus.rest-client.weather-api.url", String.class).orElse(""));
    }

    @Test
    @Order(2)
    public void testPanacheActiveRecordList() {
        given()
            .when().get("/parks")
            .then()
                .statusCode(200)
                .body("name", hasItem("Central Park"))
                .body("name", hasItem("Retiro Park"));

        given()
            .queryParam("city", "Madrid")
            .when().get("/parks/search")
            .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].name", equalTo("Retiro Park"));

        given()
            .queryParam("region", "Northeast")
            .when().get("/parks/search")
            .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].name", equalTo("Central Park"))
                .body("[0].region.country", equalTo("USA"));

        given()
            .when().get("/parks/search")
            .then()
                .statusCode(200)
                .body("name", hasItem("Central Park"))
                .body("name", hasItem("Retiro Park"));
    }

    @Test
    @Order(3)
    public void testJwtIssueAndSecurityContextAndClaims() {
        // Unauthenticated -> 401
        given()
            .when().get("/parks/whoami")
            .then()
                .statusCode(401);

        // Ranger token from AuthResource
        String rangerToken = given()
            .queryParam("username", "ranger1")
            .queryParam("role", "Ranger")
            .when().post("/auth/token")
            .then()
                .statusCode(200)
                .extract().asString();

        given()
            .auth().oauth2(rangerToken)
            .when().get("/parks/whoami")
            .then()
                .statusCode(200)
                .body("user", equalTo("ranger1"))
                .body("isAdmin", equalTo(false))
                .body("department", equalTo("Operations"))
                .body("zone", equalTo("North"))
                .body("env", equalTo("dev"));

        // Admin token from AuthResource
        String adminToken = given()
            .queryParam("username", "carlos")
            .queryParam("role", "Admin")
            .when().post("/auth/token")
            .then()
                .statusCode(200)
                .extract().asString();

        given()
            .auth().oauth2(adminToken)
            .when().get("/parks/whoami")
            .then()
                .statusCode(200)
                .body("user", equalTo("carlos"))
                .body("isAdmin", equalTo(true));
    }

    @Test
    @Order(4)
    public void testJwtRbacCreatePark() {
        String newPark = """
            {
              "name": "Chapultepec",
              "city": "CDMX",
              "status": "OPEN"
            }
            """;

        String rangerToken = given()
            .queryParam("username", "ranger1")
            .queryParam("role", "Ranger")
            .when().post("/auth/token")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(rangerToken)
            .contentType(ContentType.JSON)
            .body(newPark)
            .when().post("/parks")
            .then()
                .statusCode(403);

        String adminToken = given()
            .queryParam("username", "carlos")
            .queryParam("role", "Admin")
            .when().post("/auth/token")
            .then().statusCode(200).extract().asString();

        given()
            .auth().oauth2(adminToken)
            .contentType(ContentType.JSON)
            .body(newPark)
            .when().post("/parks")
            .then()
                .statusCode(201)
                .body("name", equalTo("Chapultepec"));
    }

    @Test
    @Order(5)
    public void testRestClientMicrometerAndOtelSpan() throws NoSuchMethodException {
        given()
            .when().post("/parks/1/inspect")
            .then()
                .statusCode(200)
                .body(equalTo("Central Park:SUNNY"));

        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("inspections_count_total"));

        Method inspectMethod = ParkResource.class.getDeclaredMethod("inspect", Long.class);
        WithSpan withSpan = inspectMethod.getAnnotation(WithSpan.class);
        assertNotNull(withSpan, "inspect() must have @WithSpan");
        assertEquals("inspect-park-span", withSpan.value());

        Parameter idParam = inspectMethod.getParameters()[0];
        SpanAttribute spanAttr = idParam.getAnnotation(SpanAttribute.class);
        assertNotNull(spanAttr, "id parameter must have @SpanAttribute");
        assertEquals("park.id", spanAttr.value());
    }

    @Test
    @Order(6)
    public void testFaultToleranceFallback() {
        given()
            .when().post("/parks/2/inspect")
            .then()
                .statusCode(200)
                .body(equalTo("FALLBACK:2"));
    }

    @Test
    @Order(7)
    public void testFourChannelsReactiveMessaging() {
        InMemorySource<String> rawSource = connector.source("raw-alerts");
        InMemorySink<String> processedSink = connector.sink("processed-alerts");
        processedSink.clear();

        rawSource.send("STORM");
        awaitMessages(processedSink, 1);
        assertEquals("PROCESSED:STORM", processedSink.received().get(0).getPayload());

        InMemorySource<String> closureSource = connector.source("park-closures");
        InMemorySink<String> auditSink = connector.sink("audit-events");
        auditSink.clear();

        closureSource.send("Central Park");
        awaitMessages(auditSink, 1);
        assertEquals("CLOSED:Central Park", auditSink.received().get(0).getPayload());

        given()
            .when().get("/parks")
            .then()
                .statusCode(200)
                .body("find { it.name == 'Central Park' }.status", equalTo("CLOSED"));
    }

    @Test
    @Order(8)
    public void testReadinessHealth() {
        given()
            .when().get("/q/health/ready")
            .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("checks.name", hasItem("Exam DB Ready"));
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
