package com.redhat.training.config;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class Step2ConfigMappingTest {

    @Inject
    MappedConfigService mappedService;

    @Test
    @DisplayName("TODO 10, 11, 12 & 13: @ConfigMapping(prefix = 'gateway'), @WithDefault, @WithName y sub-grupo SupportConfig")
    void testConfigMappingInterface() {
        GatewayConfig config = mappedService.getConfig();
        assertNotNull(config, "GatewayConfig debe estar anotada con @ConfigMapping(prefix = \"gateway\") e inyectada con @Inject en MappedConfigService");

        assertEquals("PaymentGateway", config.serviceName(), "serviceName() debe mapear a gateway.service-name");
        assertEquals(10, config.maxRetries(), "maxRetries() en perfil %test debe ser 10");
        assertFalse(config.maintenanceMode(), "maintenanceMode() debe tener @WithDefault(\"false\")");
        assertEquals("X-Gateway-Key", config.headerName(), "headerName() debe tener @WithName(\"api-key-header\") y @WithDefault(\"X-Gateway-Key\")");
        assertTrue(config.debugNote().isEmpty(), "debugNote() debe ser Optional.empty() cuando no está definido");

        assertNotNull(config.support(), "El subgrupo support() no debe ser null");
        assertEquals("support@redhat.com", config.support().email(), "support().email() debe mapear a gateway.support.email");
        assertTrue(config.support().phone().isEmpty(), "support().phone() debe ser Optional.empty()");
    }

    @Test
    @DisplayName("Resumen completo generado por MappedConfigService")
    void testMappedSummary() {
        assertEquals(
                "PaymentGateway | retries=10 | maintenance=false | header=X-Gateway-Key | email=support@redhat.com | phone=N/A | note=no-debug-note",
                mappedService.getSummary()
        );
    }
}
