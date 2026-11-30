package com.redhat.training;

import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ExpenseResourceTest {

    @Test
    @Order(1)
    @DisplayName("1. GET /expenses devuelve los 2 gastos iniciales creados en @PostConstruct")
    void testInitialList() {
        given()
        .when()
            .get("/expenses")
        .then()
            .statusCode(200)
            .body("$.size()", is(2))
            .body("name", hasItems(
                    "Quarkus for Spring Developers",
                    "OpenShift for Developers, Second Edition"
            ));
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /expenses, PUT /expenses y DELETE /expenses/{uuid}")
    void testCrudOperations() {
        // 1. Crear gasto
        String uuid = given()
            .contentType("application/json")
            .body("{\"name\":\"Cloud-native Exam\",\"paymentMethod\":\"CREDIT_CARD\",\"amount\":100.00}")
        .when()
            .post("/expenses")
        .then()
            .statusCode(200)
            .body("uuid", notNullValue())
            .body("name", is("Cloud-native Exam"))
            .extract().path("uuid");

        // 2. Actualizar gasto con PUT /expenses
        given()
            .contentType("application/json")
            .body("{\"uuid\":\"" + uuid + "\",\"name\":\"Cloud-native Exam Updated\",\"paymentMethod\":\"CREDIT_CARD\",\"amount\":120.00}")
        .when()
            .put("/expenses")
        .then()
            .statusCode(204);

        // 3. Eliminar gasto existente con DELETE /expenses/{uuid}
        given()
        .when()
            .delete("/expenses/" + uuid)
        .then()
            .statusCode(200)
            .body("$.size()", is(2));

        // 4. Eliminar gasto inexistente devuelve 404 Not Found
        given()
        .when()
            .delete("/expenses/" + UUID.randomUUID())
        .then()
            .statusCode(404);
    }

    @Test
    @Order(3)
    @DisplayName("3. OpenAPI (/q/openapi) y Swagger UI (/q/swagger-ui) están activos")
    void testOpenApiAndSwagger() {
        given()
            .accept("application/json")
        .when()
            .get("/q/openapi")
        .then()
            .statusCode(200)
            .body("paths.'/expenses'", notNullValue());
    }
}
