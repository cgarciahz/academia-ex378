package com.redhat.training.conference.session;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class ExamGraderTest {

    @Inject
    SessionStore store;

    @Test
    @DisplayName("1. Liveness probe en /q/health/live devuelve 'Service is alive'")
    void testLivenessProbe() {
        given()
        .when()
            .get("/q/health/live")
        .then()
            .statusCode(200)
            .body("checks[0].name", equalToIgnoringCase("Service is alive"));
    }

    @Test
    @DisplayName("2. Readiness probe en /q/health/ready devuelve 'Service is ready'")
    void testReadinessProbe() {
        given()
        .when()
            .get("/q/health/ready")
        .then()
            .statusCode(200)
            .body("checks.name", hasItem("Service is ready"));
    }

    @Test
    @DisplayName("3. @Fallback en GET /sessions invoca allSessionsFallback cuando falla el servicio")
    void testAllSessionsFallback() {
        store.simulateRemoteFailure = true;
        given()
        .when()
            .get("/sessions")
        .then()
            .statusCode(200)
            .body("[0].id", equalTo("s-1-1"));
    }

    @Test
    @DisplayName("4. @CircuitBreaker + @Fallback en GET /sessions/{id} abre el circuito tras 2 fallos")
    void testCircuitBreakerAndFallback() {
        store.simulateRemoteFailure = true;
        store.circuitCalls = 0;

        // Llamada 1 y 2 fallan y llenan la ventana requestVolumeThreshold = 2
        given().when().get("/sessions/s-1-1").then().statusCode(200).body("id", equalTo("s-1-1"));
        given().when().get("/sessions/s-1-1").then().statusCode(200).body("id", equalTo("s-1-1"));
        assertEquals(2, store.circuitCalls);

        // Llamada 3: El circuito está ABIERTO, por lo que NO debe entrar a store.findById (circuitCalls sigue en 2)
        given().when().get("/sessions/s-1-1").then().statusCode(200).body("id", equalTo("s-1-1"));
        assertEquals(2, store.circuitCalls, "Cuando el CircuitBreaker está abierto, no debe invocar el método original");
    }

    @Test
    @DisplayName("5. @Timeout en findSessionSpeakers aborta la espera por TimeoutException")
    void testTimeout() {
        given()
        .when()
            .get("/sessions/s-1-1/speakers")
        .then()
            .statusCode(200)
            .body("id", equalTo("s-1-1"));
    }

    @Test
    @DisplayName("6. @Retry en PUT /sessions/{id}/speakers reintenta ante InternalServerErrorException")
    void testRetry() {
        store.retryCounter = 1;
        given()
            .contentType("application/json")
        .when()
            .put("/sessions/s-1-1/speakers")
        .then()
            .statusCode(200)
            .body("id", equalTo("s-1-1"));
    }
}
