# EX378 Comprehensive Review — Smart Parks (Guided Exam Lab)

## Scenario
You are finalizing the **Smart Parks** microservice (`parks`), which integrates all core **Red Hat EX378 (DO378)** objectives:
1. **Configuration & OpenAPI** (`application.properties`, `@Operation`)
2. **Persistence with Hibernate ORM & Panache** (`@Entity`, `PanacheEntity`)
3. **REST Services & Security (JWT)** (`@Path`, `@GET`, `@PUT`, `@POST`, `@RolesAllowed`, `mp.jwt.verify.*`)
4. **Reactive REST Client & Mutiny** (`@RegisterRestClient`, `@RestClient`, `Uni<List<WeatherWarning>>`)
5. **Fault Tolerance** (`@Timeout`, `@Fallback`)
6. **Reactive Messaging (Kafka)** (`@Incoming`, `@Channel`, `Emitter`)
7. **Health Checks** (`@Readiness`, `HealthCheck`)
8. **Observability (Micrometer & OpenTelemetry)** (`MeterRegistry`, `counter(...)`, `@WithSpan`, `quarkus.otel.service.name`)

## Tasks (Follow the `TODO`s in order)
1. **`src/main/resources/application.properties`** (`TODO 1.1` – `1.4`):
   - Set OpenAPI title to `Parks service API`.
   - Set REST client URL for `weather-api` to `http://localhost:8081/mock-weather`.
   - Configure JWT issuer (`https://example.com/issuer`), public key (`publicKey.pem`), and private key (`privateKey.pem`).
   - Set `quarkus.otel.service.name=parks-service`.
2. **`src/main/java/com/redhat/smartcity/Park.java`** (`TODO 2`):
   - Annotate as `@Entity` and extend `PanacheEntity`.
3. **`src/main/java/com/redhat/smartcity/weather/WeatherService.java`** (`TODO 3`):
   - Add `@Path("/warnings")`, `@RegisterRestClient(configKey = "weather-api")`, `@GET`, `@Path("/{city}")`, and `@PathParam("city")`.
4. **`src/main/java/com/redhat/smartcity/ParkGuard.java`** (`TODO 4.1` – `4.4`):
   - Inject `@RestClient WeatherService` and `MeterRegistry`.
   - Annotate `checkWeatherForPark` with `@Timeout`, `@Fallback(fallbackMethod = "assumeNoWarnings")`, and `@WithSpan("check-weather-span")`.
   - Increment counter `"parksAffected.count"` when a park is closed.
5. **`src/main/java/com/redhat/smartcity/ParksResource.java`** (`TODO 5.1` – `5.4`):
   - Expose `/parks` (`GET`, `PUT` with `@RolesAllowed("Admin")` and `@Transactional`, `POST /{id}/weathercheck` with `@Transactional` and `@PathParam("id")`) and `@Operation` metadata.
6. **`src/main/java/com/redhat/smartcity/WeatherWarningsProcessor.java`** (`TODO 6.1` – `6.3`):
   - Mark `@ApplicationScoped`, inject `@Channel("parks-under-warning") Emitter<List<Park>>`, and annotate `processWeatherWarning` with `@Incoming("weather-warnings")` and `@Transactional`.
7. **`src/main/java/com/redhat/smartcity/ParksHealthCheck.java`** (`TODO 7`):
   - Implement `@Readiness` `HealthCheck` returning `HealthCheckResponse.up("Parks database is ready")` when `Park.count() >= 0`.

## Verification
Run the exam grader test suite:
```bash
mvn test
```
All 8 tests in `SmartParksExamTest` must pass.
