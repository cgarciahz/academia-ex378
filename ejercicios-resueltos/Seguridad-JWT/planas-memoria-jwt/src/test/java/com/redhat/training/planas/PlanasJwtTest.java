package com.redhat.training.planas;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class PlanasJwtTest {

    @Inject
    Plana1GenerarJwt jwtGen;

    @Test
    @DisplayName("Plana 1: Genera tokens JWT válidos firmados con privateKey.pem")
    void testGenerarTokens() {
        String t1 = jwtGen.generarTokenAdmin();
        assertNotNull(t1);
        assertTrue(t1.split("\\.").length == 3, "Un JWT siempre tiene 3 partes separadas por puntos");

        String t2 = jwtGen.generarTokenRanger();
        assertNotNull(t2);
        assertTrue(t2.split("\\.").length == 3);

        String t3 = jwtGen.generarTokenPersonalizado("carlos@redhat.com", "Admin");
        assertNotNull(t3);
        assertTrue(t3.split("\\.").length == 3);
    }

    @Test
    @DisplayName("Plana 2A: @PermitAll funciona sin token y @DenyAll bloquea siempre")
    void testPermitAllYDenyAll() {
        given()
        .when()
            .get("/plana-seguridad/publico")
        .then()
            .statusCode(200)
            .body(is("PUBLICO_OK"));

        String adminToken = jwtGen.generarTokenAdmin();
        given()
            .header("Authorization", "Bearer " + adminToken)
        .when()
            .get("/plana-seguridad/bloqueado")
        .then()
            .statusCode(403);
    }

    @Test
    @DisplayName("Plana 2B: @RolesAllowed('Admin') devuelve 401 sin token, 403 con otro rol y 200 con Admin")
    void testRolesAllowedAdmin() {
        // Sin token -> 401 Unauthorized
        given().when().get("/plana-seguridad/solo-admin").then().statusCode(401);

        // Con token Ranger (sin rol Admin) -> 403 Forbidden
        String rangerToken = jwtGen.generarTokenRanger();
        given()
            .header("Authorization", "Bearer " + rangerToken)
        .when()
            .get("/plana-seguridad/solo-admin")
        .then()
            .statusCode(403);

        // Con token Admin -> 200 OK y lee jwt.getName()
        String adminToken = jwtGen.generarTokenAdmin();
        given()
            .header("Authorization", "Bearer " + adminToken)
        .when()
            .get("/plana-seguridad/solo-admin")
        .then()
            .statusCode(200)
            .body(is("ADMIN:admin@example.com"));
    }

    @Test
    @DisplayName("Plana 2C: @RolesAllowed({'Admin', 'Ranger'}) permite Ranger y lee @Inject JsonWebToken")
    void testRolesAllowedStaffYClaims() {
        String rangerToken = jwtGen.generarTokenRanger();
        given()
            .header("Authorization", "Bearer " + rangerToken)
        .when()
            .get("/plana-seguridad/staff")
        .then()
            .statusCode(200)
            .body(is("STAFF:ranger@example.com:P-10"));
    }

    @Test
    @DisplayName("Plana 3: CORS permite peticiones desde http://localhost:3000")
    void testCorsHeaders() {
        given()
            .header("Origin", "http://localhost:3000")
        .when()
            .get("/plana-seguridad/publico")
        .then()
            .statusCode(200)
            .header("Access-Control-Allow-Origin", "http://localhost:3000");
    }
}
