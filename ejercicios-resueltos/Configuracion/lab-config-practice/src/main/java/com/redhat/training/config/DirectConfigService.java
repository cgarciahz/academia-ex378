package com.redhat.training.config;

import java.util.Optional;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * FORMA 1: Inyección directa de propiedades individuales con @ConfigProperty
 */
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class DirectConfigService {

    // TODO 4: Inyecta la propiedad "gateway.service-name" usando @ConfigProperty
    @ConfigProperty(name="gateway.service-name")
    String serviceName;

    // TODO 5: Inyecta la propiedad "gateway.timeout-ms" con un defaultValue = "2500"
    // (Esta propiedad NO está en application.properties, por lo que usará el defaultValue)
    @ConfigProperty (name = "gateway.timeout-ms", defaultValue = "2500")
    int timeoutMs;

    // TODO 6: Inyecta la propiedad opcional "gateway.optional-token" usando @ConfigProperty
    // sin defaultValue, envolviéndola en Optional<String>
    @ConfigProperty(name="gateway.optional-token")
    Optional<String> optionalToken = Optional.empty();

    // TODO 7: Inyecta la propiedad "gateway.welcome-banner" (que usa expresiones ${VAR:default})
    @ConfigProperty(name = "gateway.welcome-banner")
    String welcomeBanner;

    // TODO 8: Inyecta la propiedad "gateway.max-retries" (que cambia según el perfil %dev / %test)
    @ConfigProperty(name = "gateway.max-retries")
    int maxRetries;

    public String getServiceName() {
        return serviceName;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public String getTokenOrFallback() {
        // TODO 9: Retorna el valor contenido en optionalToken si está presente,
        // o el texto "NO_TOKEN" si está vacío (usa .orElse("NO_TOKEN"))
        return this.optionalToken.orElse("NO_TOKEN");
        
    }

    public String getWelcomeBanner() {
        return welcomeBanner;
    }

    public int getMaxRetries() {
        return maxRetries;
    }
}
