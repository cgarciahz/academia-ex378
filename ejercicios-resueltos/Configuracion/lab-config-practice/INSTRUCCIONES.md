# 🎯 Laboratorio Práctico EX378: Configuración y Perfiles de Entorno

Este proyecto fue creado específicamente para que practiques y verifiques con tests automatizados **todas las formas** en que el examen **EX378** evalúa el objetivo:
> *"Provide and obtain configuration properties through several environment-aware sources made available through dependency injection or lookup"*

---

## 🛑 ¿Por qué se pierde puntaje en este objetivo durante el examen?

1. **Confundir `@ConfigProperty` con `@Inject` en `@ConfigMapping`**:
   - Para propiedades individuales se usa `@ConfigProperty(name = "...")` (de `org.eclipse.microprofile.config.inject.ConfigProperty`).
   - Para una interfaz anotada con `@ConfigMapping(prefix = "...")` se inyecta con **`@Inject`**, **nunca** con `@ConfigProperty`.
2. **Propiedades opcionales que rompen el arranque (`DeploymentException`)**:
   - Si una propiedad **no existe** en `application.properties` y no tiene `defaultValue` ni `@WithDefault`, Quarkus **falla al arrancar** a menos que el tipo sea `Optional<T>`.
3. **Regla de nombres `camelCase` vs `kebab-case` en `@ConfigMapping`**:
   - En una interfaz `@ConfigMapping(prefix = "gateway")`, el método `String serviceName();` busca automáticamente `gateway.service-name` en `application.properties`.
   - Si el nombre de la propiedad en `application.properties` es distinto al nombre del método, debes usar `@WithName("nombre-exacto")`.
4. **Olvidar cómo hacer Lookup programático (`ConfigProvider`)**:
   - Cuando el examen pide leer una propiedad desde una clase utilitaria (`static`) o un POJO que no es un bean CDI, no puedes usar `@Inject` ni `@ConfigProperty`. Debes usar:
     `ConfigProvider.getConfig().getValue("mi.propiedad", String.class)` o `getOptionalValue(...)`.

---

## 🚀 Cómo probar tu avance paso a paso

Abre una terminal en la carpeta `lab-config-practice` y ejecuta los tests a medida que completas los **15 TODOs**:

### 1. Probar Paso 1 (`application.properties` + `@ConfigProperty` + `Optional<T>` + `${VAR:default}` + `%test.`):
```bash
./mvnw test -Dtest=Step1DirectConfigTest
```

### 2. Probar Paso 2 (`@ConfigMapping` + `@WithDefault` + `@WithName` + Subgrupos):
```bash
./mvnw test -Dtest=Step2ConfigMappingTest
```

### 3. Probar Paso 3 (`ConfigProvider.getConfig()` Lookup + Endpoints REST):
```bash
./mvnw test -Dtest=Step3LookupAndRestTest
```

### 4. Ejecutar TODA la suite de calificación (10 tests en total):
```bash
./mvnw test
```

---

## 📋 Lista de Tareas (15 TODOs)

### Paso 1: Archivo `src/main/resources/application.properties` y `DirectConfigService.java`
1. En [`application.properties`](src/main/resources/application.properties):
   - **TODO 1**: Define las propiedades base:
     - `gateway.service-name = PaymentGateway`
     - `gateway.max-retries = 3`
     - `gateway.support.email = support@redhat.com`
   - **TODO 2**: Define `gateway.welcome-banner` usando expresiones de propiedades:
     - `gateway.welcome-banner = Welcome to ${gateway.service-name} [${GATEWAY_ENV:local}]`
   - **TODO 3**: Define los overrides por perfil para `gateway.max-retries`:
     - `%dev.gateway.max-retries = 5`
     - `%test.gateway.max-retries = 10`
2. En [`DirectConfigService.java`](src/main/java/com/redhat/training/config/DirectConfigService.java):
   - **TODO 4**: Anota `serviceName` con `@ConfigProperty(name = "gateway.service-name")`.
   - **TODO 5**: Anota `timeoutMs` con `@ConfigProperty(name = "gateway.timeout-ms", defaultValue = "2500")`.
   - **TODO 6**: Anota `optionalToken` con `@ConfigProperty(name = "gateway.optional-token")`.
   - **TODO 7**: Anota `welcomeBanner` con `@ConfigProperty(name = "gateway.welcome-banner")`.
   - **TODO 8**: Anota `maxRetries` con `@ConfigProperty(name = "gateway.max-retries")`.
   - **TODO 9**: En `getTokenOrFallback()`, retorna `optionalToken.orElse("NO_TOKEN")`.

### Paso 2: Interfaz `GatewayConfig.java` y `MappedConfigService.java`
1. En [`GatewayConfig.java`](src/main/java/com/redhat/training/config/GatewayConfig.java):
   - **TODO 10**: Anota la interfaz con `@ConfigMapping(prefix = "gateway")`.
   - **TODO 11**: Anota `boolean maintenanceMode()` con `@WithDefault("false")`.
   - **TODO 12**: Anota `String headerName()` con `@WithName("api-key-header")` y `@WithDefault("X-Gateway-Key")`.
2. En [`MappedConfigService.java`](src/main/java/com/redhat/training/config/MappedConfigService.java):
   - **TODO 13**: Inyecta `GatewayConfig config;` usando `@Inject`.

### Paso 3: Búsqueda Programática en `ConfigLookupUtil.java`
1. En [`ConfigLookupUtil.java`](src/main/java/com/redhat/training/config/ConfigLookupUtil.java):
   - **TODO 14**: En `lookupRequiredString(String propertyName)`, retorna:
     `ConfigProvider.getConfig().getValue(propertyName, String.class);`
   - **TODO 15**: En `lookupOptionalInt(String propertyName)`, retorna:
     `ConfigProvider.getConfig().getOptionalValue(propertyName, Integer.class);`

---

## 🧪 Prueba Interactiva (Sobrescritura por Variables de Entorno y CLI)

Una vez que pasen los tests, puedes levantar el servidor en modo desarrollo:
```bash
./mvnw quarkus:dev
```
Y probar en otra terminal cómo cambian los valores según la fuente de configuración:
1. **Consultar `@ConfigProperty` en perfil `%dev` (verás `maxRetries: 5`)**:
   ```bash
   curl -s http://localhost:8080/api/config/direct | jq
   ```
2. **Consultar `@ConfigMapping`**:
   ```bash
   curl -s http://localhost:8080/api/config/mapped | jq
   ```
3. **Consultar por Lookup programático**:
   ```bash
   curl -s http://localhost:8080/api/config/lookup/gateway.support.email | jq
   ```
4. **Sobrescribir la variable de entorno `GATEWAY_ENV` y `GATEWAY_MAX_RETRIES`**:
   ```bash
   GATEWAY_ENV=production GATEWAY_MAX_RETRIES=99 ./mvnw quarkus:dev
   ```
   *(Si vuelves a hacer `curl -s http://localhost:8080/api/config/direct`, verás `"welcomeBanner": "Welcome to PaymentGateway [production]"`).*
