package com.redhat.training.editorial;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.startsWith;

@QuarkusTest
public class Step2PanacheRestCrudTest {

    @BeforeEach
    @Transactional
    void cleanDb() {
        Author.<Author>listAll().forEach(a -> a.delete());
        Article.deleteAll();
    }

    @Test
    @DisplayName("1. POST /authors guarda en BD con @Transactional y retorna 201 Created con headers Location e id")
    void testCreateAuthorWithArticles() {
        String payload = "{\"name\":\"Ada Lovelace\",\"department\":\"R&D\",\"articles\":[{\"title\":\"Intro to Quarkus\",\"readingTimeMinutes\":12}]}";

        given()
            .contentType("application/json")
            .body(payload)
        .when()
            .post("/authors")
        .then()
            .statusCode(201)
            .header("Location", startsWith("http://"))
            .body("name", is("Ada Lovelace"))
            .body("articles.size()", is(1))
            .body("articles[0].title", is("Intro to Quarkus"));
    }

    @Test
    @DisplayName("2. GET /authors soporta Sort.by(sortBy) y .page(pageIndex, pageSize).list()")
    void testSortingAndPagination() {
        given().contentType("application/json")
            .body("{\"name\":\"Zoe\",\"department\":\"DevOps\",\"articles\":[]}")
            .when().post("/authors").then().statusCode(201);

        given().contentType("application/json")
            .body("{\"name\":\"Alan\",\"department\":\"Security\",\"articles\":[]}")
            .when().post("/authors").then().statusCode(201);

        // Por defecto ordena por id (Zoe primero, Alan segundo)
        given()
        .when()
            .get("/authors")
        .then()
            .statusCode(200)
            .body("$.size()", is(2))
            .body("[0].name", is("Zoe"))
            .body("[1].name", is("Alan"));

        // Ordenando por name (Alan primero, Zoe segundo)
        given()
        .when()
            .get("/authors?sortBy=name")
        .then()
            .statusCode(200)
            .body("[0].name", is("Alan"))
            .body("[1].name", is("Zoe"));

        // Paginación pageSize=1 & pageIndex=1
        given()
        .when()
            .get("/authors?pageSize=1&pageIndex=1")
        .then()
            .statusCode(200)
            .body("$.size()", is(1))
            .body("[0].name", is("Alan"));
    }

    @Test
    @DisplayName("3. GET, PUT y DELETE /authors/{id} usan findByIdOptional, @Transactional y deleteById con 404")
    void testGetUpdateAndDeleteById() {
        Integer id = given()
            .contentType("application/json")
            .body("{\"name\":\"Grace\",\"department\":\"Compilers\",\"articles\":[]}")
        .when()
            .post("/authors")
        .then()
            .statusCode(201)
            .extract().path("id");

        // GET por ID existente
        given()
        .when()
            .get("/authors/" + id)
        .then()
            .statusCode(200)
            .body("name", is("Grace"));

        // GET por ID inexistente -> 404
        given()
        .when()
            .get("/authors/99999")
        .then()
            .statusCode(404);

        // PUT actualiza con @Transactional
        given()
            .contentType("application/json")
            .body("{\"name\":\"Grace Hopper\",\"department\":\"Navy Research\",\"articles\":[]}")
        .when()
            .put("/authors/" + id)
        .then()
            .statusCode(200)
            .body("name", is("Grace Hopper"))
            .body("department", is("Navy Research"));

        // DELETE existente -> 204 No Content
        given()
        .when()
            .delete("/authors/" + id)
        .then()
            .statusCode(204);

        // DELETE inexistente -> 404 Not Found
        given()
        .when()
            .delete("/authors/" + id)
        .then()
            .statusCode(404);
    }
}
