package com.redhat.training.planas;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class PlanasExtraTest {

    @Inject
    Plana3CombosYTrampas plana3;

    @Test
    @DisplayName("Plana 3A: @Retry con abortOn NO reintenta si lanza NotFoundException")
    void testRetryConAbortOn() {
        plana3.resetContadores();
        assertThrows(NotFoundException.class, () -> plana3.buscarSinReintentarSiNoExiste(true));
        assertEquals(1, plana3.getIntentosAbort(),
                "Con abortOn = NotFoundException.class solo debe ejecutarse 1 vez sin reintentos");
    }

    @Test
    @DisplayName("Plana 3B: @Fallback con skipOn deja pasar NotFoundException pero rescata otros errores")
    void testFallbackConSkipOn() {
        assertThrows(NotFoundException.class, () -> plana3.obtenerConSkipOn("404"));
        assertEquals("RESPALDO_POR_ERROR:500", plana3.obtenerConSkipOn("500"));
    }

    @Test
    @DisplayName("Plana 3C: Combo @Timeout + @Retry(maxRetries=2) + @Fallback ejecuta 3 intentos y rescata")
    void testComboTimeoutRetryFallback() throws InterruptedException {
        plana3.resetContadores();
        String res = plana3.llamadaComboLenta();
        assertEquals("COMBO_RESCATADO", res);
        assertEquals(3, plana3.getIntentosCombo(),
                "1 intento inicial + 2 reintentos por Timeout = 3 ejecuciones antes del Fallback");
    }

    @Test
    @DisplayName("Plana 3D: @CircuitBreaker abre tras 2 fallos, espera delay y sana tras successThreshold = 2")
    void testCircuitBreakerConRecuperacion() throws InterruptedException {
        assertEquals("CIRCUITO_ABIERTO", plana3.servicioConRecuperacion(true));
        assertEquals("CIRCUITO_ABIERTO", plana3.servicioConRecuperacion(true));

        // Circuito abierto -> ni siquiera intenta ejecutar el método aunque fallar=false
        assertEquals("CIRCUITO_ABIERTO", plana3.servicioConRecuperacion(false));

        // Esperamos a que pase delay = 300 ms para pasar a HALF-OPEN
        Thread.sleep(400);
        assertEquals("SERVICIO_SANO", plana3.servicioConRecuperacion(false));
        assertEquals("SERVICIO_SANO", plana3.servicioConRecuperacion(false));
    }

    @Test
    @DisplayName("Plana 4: @Startup (/q/health/started), @Readiness dinámica (.status) y Sonda Combinada")
    void testPlana4HealthAvanzado() {
        given()
        .when()
            .get("/q/health/started")
        .then()
            .statusCode(200)
            .body("checks.name", hasItem("Startup warmup complete"));

        given()
        .when()
            .get("/q/health/live")
        .then()
            .statusCode(200)
            .body("checks.name", hasItem("Combined health check"));

        given()
        .when()
            .get("/q/health/ready")
        .then()
            .statusCode(200)
            .body("checks.name", hasItem("Cache readiness"))
            .body("checks.name", hasItem("Combined health check"));

        // Simulamos que la caché cae -> /q/health/ready debe devolver 503 Service Unavailable
        try {
            Plana4HealthAvanzado.cacheLista = false;
            given()
            .when()
                .get("/q/health/ready")
            .then()
                .statusCode(503);
        } finally {
            Plana4HealthAvanzado.cacheLista = true;
        }
    }
}
