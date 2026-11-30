package com.redhat.training.planas;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class PlanasResilienciaTest {

    @Inject
    Plana2FaultTolerance plana2;

    @Test
    @DisplayName("Plana 1: Sondas @Liveness (/q/health/live) y @Readiness (/q/health/ready)")
    void testPlana1HealthChecks() {
        given()
        .when()
            .get("/q/health/live")
        .then()
            .statusCode(200)
            .body("checks.name", hasItem("Liveness check 1"));

        given()
        .when()
            .get("/q/health/ready")
        .then()
            .statusCode(200)
            .body("checks.name", hasItems("Readiness check 1", "Database readiness"));
    }

    @Test
    @DisplayName("Plana 2A: @Timeout y @Timeout + @Fallback")
    void testPlana2Timeout() {
        assertThrows(TimeoutException.class, () -> plana2.operacionLenta1());

        try {
            String res = plana2.operacionLenta2("Carlos");
            assertEquals("RESPALDO_TIMEOUT:Carlos", res);
        } catch (InterruptedException e) {
            fail(e);
        }
    }

    @Test
    @DisplayName("Plana 2B: @Retry reintenta hasta tener éxito")
    void testPlana2Retry() {
        assertEquals("EXITO_TRAS_REINTENTAR_1", plana2.reintentarOperacion1());
        assertEquals("EXITO_TRAS_REINTENTAR_2", plana2.reintentarOperacion2());
    }

    @Test
    @DisplayName("Plana 2C: @Fallback invoca el método con la misma firma y tipo de retorno")
    void testPlana2Fallback() {
        assertEquals(99, plana2.consultarPrecio("PROD-1"));
    }

    @Test
    @DisplayName("Plana 2D: @CircuitBreaker abre el circuito tras 2 fallos y redirige a @Fallback")
    void testPlana2CircuitBreaker() {
        // 2 fallos seguidos llenan requestVolumeThreshold = 2 con failureRatio = 1.0 -> ABRE el circuito
        assertEquals("CIRCUITO_EN_RESPALDO", plana2.llamadaProtegidaPorCircuito(true));
        assertEquals("CIRCUITO_EN_RESPALDO", plana2.llamadaProtegidaPorCircuito(true));

        // Aunque ahora pasemos fallar = false, como el circuito quedó ABIERTO por 10000 ms, devuelve el fallback al instante:
        assertEquals("CIRCUITO_EN_RESPALDO", plana2.llamadaProtegidaPorCircuito(false));
    }
}
