# 🎯 EX378 Guided Exam Practice (English): MicroProfile JWT RBAC & CORS

Complete **`TODO 1`** through **`TODO 8`** across the three files below. Each TODO includes exam-style requirements in English along with a short hint.

## Tasks

1. **[`application.properties`](src/main/resources/application.properties)** (`TODO 1` – `TODO 2`):
   - Configure JWT verification (`mp.jwt.verify.issuer=https://smartcity.redhat.com` and `mp.jwt.verify.publickey.location=publicKey.pem`).
   - Configure JWT signing (`smallrye.jwt.sign.key.location=privateKey.pem`).
   - Enable CORS (`quarkus.http.cors=true` and `quarkus.http.cors.origins=http://localhost:8080`).

2. **[`JwtTokenIssuer.java`](src/main/java/com/redhat/smartcity/JwtTokenIssuer.java)** (`TODO 3`):
   - Build and sign a JWT with `Jwt.issuer(...).upn(...).subject(...).audience(...).groups(...).claim(...).sign()`.

3. **[`ParksResource.java`](src/main/java/com/redhat/smartcity/ParksResource.java)** (`TODO 4` – `TODO 8`):
   - Inject `JsonWebToken`.
   - Annotate `listParks()` with `@PermitAll`.
   - Annotate `updatePark()` with `@RolesAllowed("Admin")`.
   - Annotate `getBadgeInfo()` with `@RolesAllowed({ "Admin", "Ranger" })` and return `jwt.getName() + ":" + jwt.getClaim("badge")`.
   - Annotate `deletePark()` with `@DenyAll`.

## Verify Your Solution
```bash
cd "/home/carlos/Documentos/Estudio Quarkus/ejercicios/Seguridad-JWT/lab-jwt-guided-en"
mvn test
```
