# ✅ Solución de Referencia — `lab-config-practice`

Intenta resolver primero todos los TODOs guiándote por [`INSTRUCCIONES.md`](INSTRUCCIONES.md). Si te atoras en algún paso, aquí tienes la solución exacta de los 4 archivos.

---

## 1. `src/main/resources/application.properties`
```properties
gateway.service-name = PaymentGateway
gateway.max-retries = 3
gateway.support.email = support@redhat.com

gateway.welcome-banner = Welcome to ${gateway.service-name} [${GATEWAY_ENV:local}]

%dev.gateway.max-retries = 5
%test.gateway.max-retries = 10
```

---

## 2. `src/main/java/com/redhat/training/config/DirectConfigService.java`
```java
package com.redhat.training.config;

import java.util.Optional;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class DirectConfigService {

    @ConfigProperty(name = "gateway.service-name")
    String serviceName;

    @ConfigProperty(name = "gateway.timeout-ms", defaultValue = "2500")
    int timeoutMs;

    @ConfigProperty(name = "gateway.optional-token")
    Optional<String> optionalToken;

    @ConfigProperty(name = "gateway.welcome-banner")
    String welcomeBanner;

    @ConfigProperty(name = "gateway.max-retries")
    int maxRetries;

    public String getServiceName() {
        return serviceName;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public String getTokenOrFallback() {
        return optionalToken.orElse("NO_TOKEN");
    }

    public String getWelcomeBanner() {
        return welcomeBanner;
    }

    public int getMaxRetries() {
        return maxRetries;
    }
}
```

---

## 3. `src/main/java/com/redhat/training/config/GatewayConfig.java`
```java
package com.redhat.training.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;
import java.util.Optional;

@ConfigMapping(prefix = "gateway")
public interface GatewayConfig {

    String serviceName();

    int maxRetries();

    @WithDefault("false")
    boolean maintenanceMode();

    @WithName("api-key-header")
    @WithDefault("X-Gateway-Key")
    String headerName();

    Optional<String> debugNote();

    Optional<String> welcomeBanner();

    SupportConfig support();

    interface SupportConfig {
        String email();
        Optional<String> phone();
    }
}
```

---

## 4. `src/main/java/com/redhat/training/config/MappedConfigService.java`
```java
package com.redhat.training.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MappedConfigService {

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
```

---

## 5. `src/main/java/com/redhat/training/config/ConfigLookupUtil.java`
```java
package com.redhat.training.config;

import java.util.Optional;
import org.eclipse.microprofile.config.ConfigProvider;

public final class ConfigLookupUtil {

    private ConfigLookupUtil() {
    }

    public static String lookupRequiredString(String propertyName) {
        return ConfigProvider.getConfig().getValue(propertyName, String.class);
    }

    public static Optional<Integer> lookupOptionalInt(String propertyName) {
        return ConfigProvider.getConfig().getOptionalValue(propertyName, Integer.class);
    }
}
```
