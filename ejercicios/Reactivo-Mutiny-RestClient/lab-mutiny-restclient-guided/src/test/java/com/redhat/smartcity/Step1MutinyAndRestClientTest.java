package com.redhat.smartcity;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class Step1MutinyAndRestClientTest {

    @Test
    @DisplayName("1. @NonBlocking y @Blocking funcionan en GET /parks/ping y GET /parks/slow-report")
    void testBlockingAndNonBlockingEndpoints() {
        given()
        .when()
            .get("/parks/ping")
        .then()
            .statusCode(200)
            .body(is("PONG-NON-BLOCKING"));

        given()
        .when()
            .get("/parks/slow-report")
        .then()
            .statusCode(200)
            .body(is("REPORT-GENERATED-ON-WORKER-THREAD"));
    }

    @Test
    @DisplayName("2. Multi<Park> devuelve la colección de parques en GET /parks")
    void testMultiStreamParks() {
        given()
        .when()
            .get("/parks")
        .then()
            .statusCode(200)
            .body("$.size()", is(2));
    }

    @Test
    @DisplayName("3. WeatherClient (@RegisterRestClient) + .onItem().transform(...) transforma la lista en un resumen String")
    void testOnItemTransformSummary() {
        given()
        .when()
            .get("/parks/summary/Madrid")
        .then()
            .statusCode(200)
            .body(is("City Madrid has 2 warnings"));

        given()
        .when()
            .get("/parks/summary/Valencia")
        .then()
            .statusCode(200)
            .body(is("City Valencia has 0 warnings"));
    }

    @Test
    @DisplayName("4. ParkGuard usa .onItem().invoke(...) y .replaceWithVoid() para cerrar parques con alerta Roja/Naranja")
    void testOnItemInvokeAndReplaceWithVoid() {
        // Madrid tiene alerta Red -> el parque 1 debe pasar a CLOSED
        given()
            .contentType("application/json")
        .when()
            .post("/parks/1/weathercheck")
        .then()
            .statusCode(200)
            .body("name", is("Retiro Park"))
            .body("status", is("CLOSED"));

        // Valencia no tiene alertas -> el parque 2 se mantiene OPEN
        given()
            .contentType("application/json")
        .when()
            .post("/parks/2/weathercheck")
        .then()
            .statusCode(200)
            .body("name", is("Central Park"))
            .body("status", is("OPEN"));
    }
}
