package com.redhat.smartcity;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class ExamGraderTest {

    @Test
    void testNonBlockingAndBlockingAnnotations() {
        given().when().get("/parks/health").then().statusCode(200).body(is("OK"));
        given().when().get("/parks/audit").then().statusCode(200).body(is("AUDIT-DONE"));
    }

    @Test
    void testMultiListParks() {
        given().when().get("/parks").then().statusCode(200).body("$.size()", is(2));
    }

    @Test
    void testReactiveWeatherCheckClosesParkInBarcelona() {
        given()
            .contentType("application/json")
        .when()
            .post("/parks/1/weathercheck")
        .then()
            .statusCode(200)
            .body("name", is("Guell Park"))
            .body("status", is("CLOSED"));

        given()
            .contentType("application/json")
        .when()
            .post("/parks/2/weathercheck")
        .then()
            .statusCode(200)
            .body("name", is("Retiro"))
            .body("status", is("OPEN"));
    }
}
