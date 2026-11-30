package com.redhat.smartcity;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.endsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@QuarkusTest
public class Step2MutinyMasteryDrillsTest {

    @Inject
    FlightControlService service;

    @Test
    @DisplayName("1. Uni.createFrom().item(...) y Uni.createFrom().voidItem() crean Unis en memoria")
    void testCreateFromItemAndVoid() {
        String alert = service.createInstantAlert("Runway closed").await().indefinitely();
        assertEquals("ALERT: Runway closed", alert);

        Void ack = service.acknowledgeAlert().await().indefinitely();
        assertNull(ack);
    }

    @Test
    @DisplayName("2. Multi.createFrom().items(...) + .onItem().transform(...) transforma cada elemento a mayúsculas")
    void testMultiTransformGates() {
        given()
        .when()
            .get("/control/gates")
        .then()
            .statusCode(200)
            .body("$.size()", is(3))
            .body("[0]", is("A1"))
            .body("[1]", is("B2"))
            .body("[2]", is("C3"));
    }

    @Test
    @DisplayName("3. .onItem().transform(...) extrae delayMinutes como Uni<Integer>")
    void testTransformFlightDelay() {
        given()
        .when()
            .get("/control/flights/IB100/delay")
        .then()
            .statusCode(200)
            .body(is("45"));
    }

    @Test
    @DisplayName("4. .onItem().transform(...) construye un Uni<Response> 201 Created con cabeceras Location y gate")
    void testTransformToCreatedResponse() {
        given()
            .contentType("application/json")
        .when()
            .post("/control/tickets/IB100")
        .then()
            .statusCode(201)
            .header("Location", endsWith("/control/tickets/IB100"))
            .header("gate", is("G12"))
            .body("code", is("IB100"))
            .body("state", is("DELAYED"));
    }

    @Test
    @DisplayName("5. .onItem().invoke(...) + .replaceWithVoid() audita vuelos demorados (> 30 min) en AirportBoard")
    void testInvokeAndReplaceWithVoidBoardAudit() {
        given()
            .contentType("application/json")
            .body("{\"city\":\"Bogota\",\"delayedCount\":0,\"alertActive\":false}")
        .when()
            .post("/control/board/audit")
        .then()
            .statusCode(200)
            .body("city", is("Bogota"))
            .body("delayedCount", is(2))
            .body("alertActive", is(true));
    }

    @Test
    @DisplayName("6. .onFailure().recoverWithItem(...) recupera la llamada cuando el servidor remoto lanza HTTP 500")
    void testOnFailureRecoverWithItem() {
        given()
        .when()
            .get("/control/flights/ERR999/safe")
        .then()
            .statusCode(200)
            .body("code", is("ERR999"))
            .body("state", is("FALLBACK_SAFE"));
    }
}
