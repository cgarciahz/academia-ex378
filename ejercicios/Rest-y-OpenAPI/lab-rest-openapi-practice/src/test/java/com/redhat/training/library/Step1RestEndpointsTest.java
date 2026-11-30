package com.redhat.training.library;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.startsWith;

@QuarkusTest
public class Step1RestEndpointsTest {

    @Inject
    BookStore store;

    @BeforeEach
    void setup() {
        store.clear();
    }

    @Test
    @DisplayName("POST /books retorna 201 Created con cabeceras 'Location' e 'id'")
    void testCreateBook() {
        given()
            .contentType("application/json")
            .body("{\"title\":\"Quarkus in Action\",\"author\":\"Red Hat\",\"pages\":350}")
        .when()
            .post("/books")
        .then()
            .statusCode(201)
            .header("Location", startsWith("http://"))
            .header("id", is("1"))
            .body("id", is(1))
            .body("title", is("Quarkus in Action"));
    }

    @Test
    @DisplayName("GET /books soporta @QueryParam y @DefaultValue (sortBy, pageIndex, pageSize)")
    void testListBooksWithQueryParams() {
        store.create(new Book(null, "Zen of Cloud", "Alice", 200));
        store.create(new Book(null, "Actionable Microservices", "Bob", 300));

        // Por defecto ordena por id
        given()
        .when()
            .get("/books")
        .then()
            .statusCode(200)
            .body("$.size()", is(2))
            .body("[0].title", is("Zen of Cloud"))
            .body("[1].title", is("Actionable Microservices"));

        // Ordenado por title
        given()
        .when()
            .get("/books?sortBy=title")
        .then()
            .statusCode(200)
            .body("[0].title", is("Actionable Microservices"))
            .body("[1].title", is("Zen of Cloud"));

        // Paginado pageSize=1 & pageIndex=1
        given()
        .when()
            .get("/books?pageSize=1&pageIndex=1")
        .then()
            .statusCode(200)
            .body("$.size()", is(1))
            .body("[0].title", is("Actionable Microservices"));
    }

    @Test
    @DisplayName("GET /books/{id}, PUT /books/{id} y DELETE /books/{id} manejan 200/204 y 404 NotFoundException")
    void testGetUpdateAndDeleteById() {
        Book created = store.create(new Book(null, "Initial Title", "Carlos", 150));

        // GET existente -> 200
        given()
        .when()
            .get("/books/" + created.id)
        .then()
            .statusCode(200)
            .body("title", is("Initial Title"));

        // GET inexistente -> 404
        given()
        .when()
            .get("/books/999")
        .then()
            .statusCode(404);

        // PUT existente -> 200
        given()
            .contentType("application/json")
            .body("{\"title\":\"Updated Title\",\"author\":\"Carlos\",\"pages\":180}")
        .when()
            .put("/books/" + created.id)
        .then()
            .statusCode(200)
            .body("title", is("Updated Title"))
            .body("pages", is(180));

        // PUT inexistente -> 404
        given()
            .contentType("application/json")
            .body("{\"title\":\"Updated Title\",\"author\":\"Carlos\",\"pages\":180}")
        .when()
            .put("/books/999")
        .then()
            .statusCode(404);

        // DELETE existente -> 204 No Content
        given()
        .when()
            .delete("/books/" + created.id)
        .then()
            .statusCode(204);

        // DELETE inexistente -> 404
        given()
        .when()
            .delete("/books/" + created.id)
        .then()
            .statusCode(404);
    }
}
