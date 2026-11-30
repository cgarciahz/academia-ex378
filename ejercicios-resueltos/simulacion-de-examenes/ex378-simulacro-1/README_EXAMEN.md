# EX378 Exam Simulation 1 — Full 11-Objective Challenge

This simulation reproduces the exact patterns you encountered on the real EX378 exam:
1. **`application.properties`** (`TODO 1`): Environment-aware configuration (`${VAR:default}`), OpenAPI title, REST Client URL, JWT issuer/keys, OpenTelemetry service name.
2. **`Park.java`** (`TODO 2`): Replace `FakePanacheEntity` stub with real `@Entity` + `PanacheEntity` (Active Record with public fields) and Panache query methods (`findByCity`, `findOpenParks`).
3. **`AuthResource.java`** (`TODO 3`): Issue a signed JWT with `upn`, `groups`, a string claim (`department`), and an **object claim** (`profile` as `Map`).
4. **`WeatherClient.java`** (`TODO 4`): Reactive REST Client (`@RegisterRestClient(configKey = "weather-api")`).
5. **`ParkResource.java`** (`TODO 5`):
   - `@ConfigProperty` injection
   - `@RolesAllowed`, `@Context SecurityContext`, and `JsonWebToken` (reading string & `JsonObject` claims)
   - `@Operation`, `@Transactional`, `@Timeout(500)`, `@Fallback`, `@WithSpan`, `@SpanAttribute`, and Micrometer `Counter`.
6. **`AlertProcessor.java`** (`TODO 6`): 4 Reactive Messaging channels (`raw-alerts`, `processed-alerts`, `audit-events`, `park-closures`).
7. **`SystemHealthCheck.java`** (`TODO 7`): `@Readiness` `HealthCheck` named `"Exam DB Ready"`.

## How to Run Evaluation
```bash
sdk use java 17.0.12-tem
export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock
export TESTCONTAINERS_RYUK_DISABLED=true
mvn test
```
All 8 tests in `ExamEvaluationTest` must pass (`Tests run: 8, Failures: 0, Errors: 0`).
