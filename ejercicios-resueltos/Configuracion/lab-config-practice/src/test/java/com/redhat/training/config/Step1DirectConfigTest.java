package com.redhat.training.config;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class Step1DirectConfigTest {

    @Inject
    DirectConfigService directService;

    @Test
    @DisplayName("TODO 1 & 4: Inyección básica de @ConfigProperty(name = 'gateway.service-name')")
    void testServiceName() {
        assertEquals("PaymentGateway", directService.getServiceName(),
                "gateway.service-name debe ser 'PaymentGateway' e inyectarse con @ConfigProperty");
    }

    @Test
    @DisplayName("TODO 5: Uso de defaultValue = '2500' en @ConfigProperty cuando no existe en application.properties")
    void testDefaultValue() {
        assertEquals(2500, directService.getTimeoutMs(),
                "gateway.timeout-ms debe tomar su defaultValue = '2500'");
    }

    @Test
    @DisplayName("TODO 6 & 9: Propiedad opcional Optional<String> retorna 'NO_TOKEN' cuando no está configurada")
    void testOptionalProperty() {
        assertEquals("NO_TOKEN", directService.getTokenOrFallback(),
                "Cuando gateway.optional-token no existe, getTokenOrFallback() debe devolver 'NO_TOKEN'");
    }

    @Test
    @DisplayName("TODO 2 & 7: Expresión ${gateway.service-name} y ${GATEWAY_ENV:local} en application.properties")
    void testPropertyExpression() {
        assertEquals("Welcome to PaymentGateway [local]", directService.getWelcomeBanner(),
                "gateway.welcome-banner debe expandir '${gateway.service-name}' y '${GATEWAY_ENV:local}'");
    }

    @Test
    @DisplayName("TODO 3 & 8: Perfil %test sobrescribe gateway.max-retries a 10 durante la ejecución de tests")
    void testProfileOverrideInTest() {
        assertEquals(10, directService.getMaxRetries(),
                "En @QuarkusTest se activa el perfil %test, por lo que %test.gateway.max-retries debe valer 10");
    }
}
