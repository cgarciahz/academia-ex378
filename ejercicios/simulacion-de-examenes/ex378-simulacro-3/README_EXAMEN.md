# EX378 Exam Simulation 3 — Smart Clinic Triage (All 11 Objectives)

New domain (**Smart Clinic Triage**) covering all 11 EX378 objectives in **Panache Active Record** mode:

1. **`application.properties`** (`TODO 1`): All required properties are already written and **commented out** — review and uncomment them!
2. **`Patient.java`** (`TODO 2`): Active Record `@Entity`, `PanacheEntity`, `@ManyToOne` `Department`, multi-column sort (`Sort.by("severity").descending().and("id").ascending()`), pagination (`Page.of`), `count(...)`, and bulk Panache `update(...)` (`dischargeByRecordCode`).
3. **`ClinicAuthResource.java`** (`TODO 3`): Issue signed JWT with `"shift"` and object claim `"badge"`.
4. **`LabClient.java`** (`TODO 4`): Reactive REST Client (`configKey = "lab-api"`).
5. **`LabService.java`** (`TODO 5`): `@Retry`, `@Timeout`, **`@CircuitBreaker`**, `@Fallback`, `@WithSpan`, `@SpanAttribute`, `@Timed`, `@PostConstruct` Gauge, and Counter.
6. **`PatientResource.java`** (`TODO 6`): `@DenyAll` at class level + `@PermitAll` / `@RolesAllowed`, `@ConfigProperty` validation, OpenAPI `@Operation` + `@APIResponse`, `SecurityContext` + `JsonWebToken` + `JsonObject`.
7. **`TriageEventProcessor.java`** (`TODO 7`): 4 Reactive Messaging channels (`triage-intake`, `triage-priority`, `discharge-audit`, `patient-discharges`).
8. **`ClinicLivenessCheck.java` & `ClinicReadinessCheck.java`** (`TODO 8`): `@Liveness` + `@Readiness` with `.withData("criticalAdmitted", ...)`.

## Run Evaluation
```bash
sdk use java 17.0.12-tem
export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock
export TESTCONTAINERS_RYUK_DISABLED=true
mvn test
```
All 10 tests in `Exam3GraderTest` must pass.
