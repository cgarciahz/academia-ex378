package com.redhat.training.billing;

import java.util.Optional;

import org.eclipse.microprofile.config.ConfigProvider;

public final class AuditConfigHelper {

    private AuditConfigHelper() {
    }

    public static String getRequiredProperty(String key) {
        // TODO: Obtain and return the required String configuration property identified by "key"
        // programmatically (without CDI injection)

        return ConfigProvider.getConfig().getValue(key, String.class);

    }

    public static Optional<Integer> getOptionalIntProperty(String key) {
        // TODO: Obtain and return the optional Integer configuration property identified by "key"
        // programmatically (without CDI injection)
        return ConfigProvider.getConfig().getOptionalValue(key, Integer.class);
    }
}
