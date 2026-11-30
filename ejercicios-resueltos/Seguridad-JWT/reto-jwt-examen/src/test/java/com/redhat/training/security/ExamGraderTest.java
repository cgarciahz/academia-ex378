package com.redhat.training.security;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class ExamGraderTest {

    @Inject
    TokenGeneratorService tokenService;

    @Test
    @DisplayName("1. @PermitAll en /conference/catalog permite acceso sin token + CORS habilitado para http://localhost:4200")
    void testPublicAndCors() {
        given()
            .header("Origin", "http://localhost:4200")
        .when()
            .get("/conference/catalog")
        .then()
            .statusCode(200)
            .header("Access-Control-Allow-Origin", "http://localhost:4200")
            .body(is("PUBLIC_CATALOG"));
    }

    @Test
    @DisplayName("2. @RolesAllowed('Admin') en PUT /conference/admin-settings valida 401, 403 y 200 con JWT real")
    void testAdminOnlyEndpoint() {
        given().when().put("/conference/admin-settings").then().statusCode(401);

        String speakerToken = tokenService.createToken("ana@redhat.com", "Speaker", "Engineering");
        given()
            .header("Authorization", "Bearer " + speakerToken)
        .when()
            .put("/conference/admin-settings")
        .then()
            .statusCode(403);

        String adminToken = tokenService.createToken("carlos@redhat.com", "Admin", "Cloud");
        given()
            .header("Authorization", "Bearer " + adminToken)
        .when()
            .put("/conference/admin-settings")
        .then()
            .statusCode(200)
            .body(is("UPDATED_BY:carlos@redhat.com:Cloud"));
    }

    @Test
    @DisplayName("3. @RolesAllowed({'Admin', 'Speaker'}) en GET /conference/sessions permite ambos roles")
    void testMultipleRoles() {
        String speakerToken = tokenService.createToken("ana@redhat.com", "Speaker", "Engineering");
        given()
            .header("Authorization", "Bearer " + speakerToken)
        .when()
            .get("/conference/sessions")
        .then()
            .statusCode(200)
            .body(is("SESSIONS_FOR:ana@redhat.com"));
    }

    @Test
    @DisplayName("4. @DenyAll en GET /conference/legacy-wipe rechaza incluso al rol Admin")
    void testDenyAll() {
        String adminToken = tokenService.createToken("carlos@redhat.com", "Admin", "Cloud");
        given()
            .header("Authorization", "Bearer " + adminToken)
        .when()
            .get("/conference/legacy-wipe")
        .then()
            .statusCode(403);
    }
}
