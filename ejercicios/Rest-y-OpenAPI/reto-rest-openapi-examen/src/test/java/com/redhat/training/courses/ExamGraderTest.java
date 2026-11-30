package com.redhat.training.courses;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.startsWith;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ExamGraderTest {

    @Inject
    CourseStore store;

    @BeforeEach
    void resetStore() {
        store.clear();
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /courses creates entity and returns 201 with Location and id headers")
    void testCreateCourse() {
        given()
            .contentType("application/json")
            .body("{\"code\":\"DO378\",\"name\":\"Cloud-native Microservices with Quarkus\",\"durationHours\":40}")
        .when()
            .post("/courses")
        .then()
            .statusCode(201)
            .header("Location", startsWith("http://"))
            .header("id", is("1"))
            .body("id", is(1))
            .body("code", is("DO378"));
    }

    @Test
    @Order(2)
    @DisplayName("2. GET /courses supports sorting and pagination query parameters with default values")
    void testListCoursesSortingAndPagination() {
        store.create(new Course(null, "DO378", "Quarkus Microservices", 40));
        store.create(new Course(null, "DO288", "OpenShift Development", 35));

        given()
        .when()
            .get("/courses")
        .then()
            .statusCode(200)
            .body("$.size()", is(2))
            .body("[0].name", is("Quarkus Microservices"))
            .body("[1].name", is("OpenShift Development"));

        given()
        .when()
            .get("/courses?sortBy=name")
        .then()
            .statusCode(200)
            .body("[0].name", is("OpenShift Development"))
            .body("[1].name", is("Quarkus Microservices"));

        given()
        .when()
            .get("/courses?pageSize=1&pageIndex=1")
        .then()
            .statusCode(200)
            .body("$.size()", is(1))
            .body("[0].name", is("OpenShift Development"));
    }

    @Test
    @Order(3)
    @DisplayName("3. GET, PUT and DELETE /courses/{id} return 200/204 or 404 when not found")
    void testGetUpdateAndDeleteCourse() {
        Course c = store.create(new Course(null, "EX378", "Quarkus Exam", 4));

        given()
        .when()
            .get("/courses/" + c.id)
        .then()
            .statusCode(200)
            .body("code", is("EX378"));

        given()
        .when()
            .get("/courses/9999")
        .then()
            .statusCode(404);

        given()
            .contentType("application/json")
            .body("{\"code\":\"EX378-V38\",\"name\":\"Quarkus 3.8 Exam\",\"durationHours\":4}")
        .when()
            .put("/courses/" + c.id)
        .then()
            .statusCode(200)
            .body("code", is("EX378-V38"));

        given()
            .contentType("application/json")
            .body("{\"code\":\"EX378-V38\",\"name\":\"Quarkus 3.8 Exam\",\"durationHours\":4}")
        .when()
            .put("/courses/9999")
        .then()
            .statusCode(404);

        given()
        .when()
            .delete("/courses/" + c.id)
        .then()
            .statusCode(204);

        given()
        .when()
            .delete("/courses/" + c.id)
        .then()
            .statusCode(404);
    }

    @Test
    @Order(4)
    @DisplayName("4. OpenAPI specification (/q/openapi) matches all required metadata and annotations")
    void testOpenApiSpecification() {
        given()
            .accept("application/json")
        .when()
            .get("/q/openapi")
        .then()
            .statusCode(200)
            .body("info.title", is("Training Courses API"))
            .body("info.version", is("2.0.0"))
            .body("paths.'/courses'.get.summary", is("Retrieves the list of courses"))
            .body("paths.'/courses'.post.summary", is("Registers a new course"))
            .body("paths.'/courses'.post.responses.'201'.description", is("Course successfully registered"))
            .body("paths.'/courses'.post.responses.'201'.headers.id.description", is("ID of the created course"))
            .body("paths.'/courses'.post.responses.'201'.headers.location.description", is("URI of the created course"))
            .body("paths.'/courses/{id}'.get.summary", is("Retrieves a single course"))
            .body("paths.'/courses/{id}'.put.summary", is("Updates an existing course"))
            .body("paths.'/courses/{id}'.delete.summary", is("Removes a course"));
    }
}
