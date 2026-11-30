package com.redhat.training.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;
import java.util.Optional;

/**
 * FORMA 2: Agrupación de propiedades fuertemente tipadas con @ConfigMapping
 *
 * Recuerda: En @ConfigMapping, los nombres de método en camelCase (ej. serviceName())
 * se mapean automáticamente a kebab-case en application.properties (ej. gateway.service-name).
 */
// TODO 10: Anota esta interfaz con @ConfigMapping usando el prefijo "gateway"
@ConfigMapping(prefix = "gateway")
public interface GatewayConfig {

    // Mapea automáticamente a "gateway.service-name"
    String serviceName();

    // Mapea automáticamente a "gateway.max-retries"
    int maxRetries();

    // TODO 11: Agrega @WithDefault("false") para que si "gateway.maintenance-mode"
    // no existe en application.properties, retorne false por defecto.
    @WithDefault("false")
    boolean maintenanceMode();

    // TODO 12: Mapea este método a la propiedad exacta "gateway.api-key-header" usando @WithName("api-key-header")
    // y ponle un valor por defecto "X-Gateway-Key" usando @WithDefault("X-Gateway-Key")
    @WithName("api-key-header")
    @WithDefault("X-Gateway-Key")
    String headerName();
    // Propiedad opcional "gateway.debug-note": si no existe en application.properties, retorna Optional.empty()
    Optional<String> debugNote();

    // Mapea a "gateway.welcome-banner" (necesario porque toda propiedad con prefijo "gateway."
    // en application.properties es validada por @ConfigMapping)
    Optional<String> welcomeBanner();

    // Sub-grupo anidado para propiedades con prefijo "gateway.support.*"
    SupportConfig support();

    interface SupportConfig {
        // Mapea a "gateway.support.email"
        String email();

        // Mapea a "gateway.support.phone" (opcional)
        Optional<String> phone();
    }
}
