package com.redhat.training.config;

import java.util.Optional;
import org.eclipse.microprofile.config.ConfigProvider;

/**
 * FORMA 3: Búsqueda programática (Lookup) con ConfigProvider.getConfig()
 *
 * Útil cuando estás en un método estático, un POJO, una entidad o un helper
 * donde NO puedes usar @Inject ni @ConfigProperty.
 */
public final class ConfigLookupUtil {

    private ConfigLookupUtil() {
    }

    /**
     * Obtiene una propiedad obligatoria como String usando ConfigProvider.
     */
    public static String lookupRequiredString(String propertyName) {
        // TODO 14: Usa ConfigProvider.getConfig().getValue(propertyName, String.class)
        // para retornar el valor de la propiedad solicitada.
        return ConfigProvider.getConfig().getValue(propertyName, String.class);
    }

    /**
     * Obtiene una propiedad opcional como Integer usando ConfigProvider.
     */
    public static Optional<Integer> lookupOptionalInt(String propertyName) {
        // TODO 15: Usa ConfigProvider.getConfig().getOptionalValue(propertyName, Integer.class)
        // para retornar un Optional<Integer> sin lanzar excepción si la propiedad no existe.
        return ConfigProvider.getConfig().getOptionalValue(propertyName, Integer.class);
    }
}
