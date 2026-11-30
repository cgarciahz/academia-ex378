package com.redhat.smartcity;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class JwtSecurityTest {

    @Inject
    JwtTokenIssuer tokenIssuer;

    @Test
    @DisplayName("1. GET /parks is public (@PermitAll) and returns CORS headers for http://localhost:8080")
    void testPublicEndpointAndCors() {
        given()
            .header("Origin", "http://localhost:8080")
        .when()
            .get("/parks")
        .then()
            .statusCode(200)
            .header("Access-Control-Allow-Origin", "http://localhost:8080")
            .body("$.size()", is(2));
    }

    @Test
    @DisplayName("2. PUT /parks/{id} enforces @RolesAllowed('Admin'): 401 without token, 403 for Ranger, 200 for Admin")
    void testUpdateParkAdminOnly() {
        String body = "{\"name\":\"Retiro\",\"city\":\"Madrid\",\"status\":\"CLOSED\"}";

        // No token -> 401
        given()
            .contentType("application/json")
            .body(body)
        .when()
            .put("/parks/1")
        .then()
            .statusCode(401);

        // Ranger token -> 403
        String rangerToken = tokenIssuer.issueToken("ranger@smartcity.com", "Ranger", "R-101");
        given()
            .header("Authorization", "Bearer " + rangerToken)
            .contentType("application/json")
            .body(body)
        .when()
            .put("/parks/1")
        .then()
            .statusCode(403);

        // Admin token -> 200
        String adminToken = tokenIssuer.issueToken("admin@smartcity.com", "Admin", "A-001");
        given()
            .header("Authorization", "Bearer " + adminToken)
            .contentType("application/json")
            .body(body)
        .when()
            .put("/parks/1")
        .then()
            .statusCode(200)
            .body("status", is("CLOSED"));
    }

    @Test
    @DisplayName("3. GET /parks/badge-info allows Admin or Ranger and reads injected JsonWebToken claims")
    void testBadgeInfoReadsJwtClaims() {
        String rangerToken = tokenIssuer.issueToken("ranger@smartcity.com", "Ranger", "R-101");
        given()
            .header("Authorization", "Bearer " + rangerToken)
        .when()
            .get("/parks/badge-info")
        .then()
            .statusCode(200)
            .body(is("ranger@smartcity.com:R-101"));
    }

    @Test
    @DisplayName("4. DELETE /parks/{id} is blocked for all roles (@DenyAll)")
    void testDeleteParkDenyAll() {
        String adminToken = tokenIssuer.issueToken("admin@smartcity.com", "Admin", "A-001");
        given()
            .header("Authorization", "Bearer " + adminToken)
        .when()
            .delete("/parks/1")
        .then()
            .statusCode(403);
    }
}
