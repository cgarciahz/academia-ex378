package com.redhat.training.library;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class Step2OpenApiSpecTest {

    @Test
    @DisplayName("El endpoint /q/openapi contiene info-title, info-version, @Operation, @APIResponse y @Header")
    void testOpenApiJsonDocument() {
        given()
            .accept("application/json")
        .when()
            .get("/q/openapi")
        .then()
            .statusCode(200)
            .body("info.title", is("Library Catalog API"))
            .body("info.version", is("1.2.0"))
            .body("info.description", is("RESTful API for managing library books"))
            .body("paths.'/books'.get.summary", is("Lists books"))
            .body("paths.'/books'.post.summary", is("Creates a new book"))
            .body("paths.'/books'.post.responses.'201'.description", is("Book created successfully"))
            .body("paths.'/books'.post.responses.'201'.headers.id.description", is("ID of the created book"))
            .body("paths.'/books'.post.responses.'201'.headers.location.description", is("URI of the created book"))
            .body("paths.'/books/{id}'.get.summary", is("Gets a book by ID"))
            .body("paths.'/books/{id}'.delete.summary", is("Deletes a book"));
    }

    @Test
    @DisplayName("Swagger UI está habilitado en /q/swagger-ui")
    void testSwaggerUiAvailable() {
        given()
        .when()
            .get("/q/swagger-ui/")
        .then()
            .statusCode(200)
            .body(containsString("swagger-ui"));
    }
}
