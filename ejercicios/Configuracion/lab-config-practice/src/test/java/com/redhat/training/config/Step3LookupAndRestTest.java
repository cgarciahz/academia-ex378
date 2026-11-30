package com.redhat.training.config;

import io.quarkus.test.junit.QuarkusTest;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class Step3LookupAndRestTest {

    @Test
    @DisplayName("TODO 14: Búsqueda programática obligatoria con ConfigProvider.getConfig().getValue(...)")
    void testProgrammaticRequiredLookup() {
        String serviceName = ConfigLookupUtil.lookupRequiredString("gateway.service-name");
        assertEquals("PaymentGateway", serviceName,
                "ConfigLookupUtil.lookupRequiredString debe usar ConfigProvider.getConfig().getValue(propertyName, String.class)");
    }

    @Test
    @DisplayName("TODO 15: Búsqueda programática opcional con ConfigProvider.getConfig().getOptionalValue(...)")
    void testProgrammaticOptionalLookup() {
        Optional<Integer> presentRetries = ConfigLookupUtil.lookupOptionalInt("gateway.max-retries");
        assertTrue(presentRetries.isPresent(), "gateway.max-retries existe y debe retornar un Optional con valor");
        assertEquals(10, presentRetries.get(), "En perfil %test gateway.max-retries vale 10");

        Optional<Integer> missingProp = ConfigLookupUtil.lookupOptionalInt("gateway.non-existent-number");
        assertTrue(missingProp.isEmpty(), "Una propiedad inexistente debe retornar Optional.empty()");
    }

    @Test
    @DisplayName("Verificación de endpoints REST (/api/config/direct, /api/config/mapped, /api/config/lookup/{key})")
    void testRestEndpoints() {
        given()
            .when().get("/api/config/direct")
            .then()
            .statusCode(200)
            .body("serviceName", is("PaymentGateway"))
            .body("timeoutMs", is(2500))
            .body("token", is("NO_TOKEN"))
            .body("welcomeBanner", is("Welcome to PaymentGateway [local]"))
            .body("maxRetries", is(10));

        given()
            .when().get("/api/config/mapped")
            .then()
            .statusCode(200)
            .body("serviceName", is("PaymentGateway"))
            .body("maxRetries", is(10))
            .body("maintenanceMode", is(false))
            .body("headerName", is("X-Gateway-Key"))
            .body("supportEmail", is("support@redhat.com"))
            .body("supportPhone", is("N/A"));

        given()
            .when().get("/api/config/lookup/gateway.service-name")
            .then()
            .statusCode(200)
            .body("key", is("gateway.service-name"))
            .body("value", is("PaymentGateway"));
    }
}
