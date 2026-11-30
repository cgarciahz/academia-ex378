package com.redhat.training.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Servicio que consume la interfaz @ConfigMapping mediante inyección CDI (@Inject)
 */
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class MappedConfigService {

    // TODO 13: Inyecta GatewayConfig usando @Inject (¡OJO! Con @ConfigMapping se usa @Inject, NO @ConfigProperty)
    @Inject
    GatewayConfig config;

    public String getSummary() {
        if (config == null) {
            return "CONFIG_NOT_INJECTED";
        }
        String note = config.debugNote().orElse("no-debug-note");
        String phone = config.support().phone().orElse("N/A");
        return String.format("%s | retries=%d | maintenance=%s | header=%s | email=%s | phone=%s | note=%s",
                config.serviceName(),
                config.maxRetries(),
                config.maintenanceMode(),
                config.headerName(),
                config.support().email(),
                phone,
                note);
    }

    public GatewayConfig getConfig() {
        return config;
    }
}
