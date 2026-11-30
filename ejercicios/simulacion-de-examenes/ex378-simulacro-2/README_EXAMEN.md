# EX378 Exam Simulation 2 — Advanced 11-Objective Challenge (Cloud Logistics)

Higher-difficulty exam simulation covering **all 11 EX378 objectives** with a new domain and harder requirements:

1. **`application.properties`** (`TODO 1`): OpenAPI title + version, env-var REST Client URL, env-var config properties (`logistics.region`, `logistics.max-weight`), JWT verify/sign, OTel service name, and OTel console log format (`%X{traceId}`, `%X{spanId}`).
2. **`Shipment.java`** (`TODO 2`): Panache **Active Record** (`@Entity`, `extends PanacheEntity`, `@ManyToOne` `Warehouse`) with 4 static query methods:
   - `findByTrackingCode` (`Optional`)
   - `findByWarehouseCountryAndMinWeight` (multi-criteria join + `Sort.by("weight").descending()`)
   - `findPagedByStatus` (`Page.of(pageIndex, pageSize)` + ascending sort)
   - `countUrgentPending` (`count(...)` with 2 criteria)
4. **`TokenResource.java`** (`TODO 4`): Issue signed JWT with simple claim `"hub"` and object claim `"permissions"` (`canApprove`, `maxLimit`).
5. **`CustomsClient.java`** (`TODO 5`): Reactive REST Client (`configKey = "customs-api"`).
6. **`CustomsService.java`** (`TODO 6`): `@Retry(maxRetries = 2, delay = 100)`, `@Timeout(500)`, `@Fallback`, `@WithSpan`, `@SpanAttribute`, `@Timed`, `@PostConstruct` Gauge (`customs.cleared.gauge`), and Counter (`customs.cleared.count`).
7. **`ShipmentResource.java`** (`TODO 7`): Class-level `@DenyAll` + method-level `@PermitAll` / `@RolesAllowed`, `@ConfigProperty` validation (`400` if overweight), OpenAPI `@Operation` + `@APIResponse`, `SecurityContext` + `JsonWebToken` + `JsonObject` claims.
8. **`LogisticsEventProcessor.java`** (`TODO 8`): 4 Reactive Messaging channels (`incoming-orders`, `validated-orders`, `dispatch-audit`, `shipment-updates`).
9. **`LogisticsLivenessCheck.java` & `LogisticsReadinessCheck.java`** (`TODO 9`): Both `@Liveness` and `@Readiness` (with `.withData("pendingUrgent", ...)`).

## Run Evaluation
```bash
sdk use java 17.0.12-tem
export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock
export TESTCONTAINERS_RYUK_DISABLED=true
mvn test
```
All 10 tests in `Exam2GraderTest` must pass.
