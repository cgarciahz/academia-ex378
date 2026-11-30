package org.acme.conference.speaker;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SpeakerResourceTest {

    private final String[] samples = {
            "{\"name\":\"Pablo\",\"organization\":\"Red Hat\",\"talks\":[{\"title\":\"Lorem ipsum dolor sit amet\",\"duration\":15}]}",
            "{\"name\":\"Noelia\",\"organization\":\"Red Hat\",\"talks\":[{\"title\":\"Consectetur adipiscing elit\",\"duration\":20}]}",
    };

    @Test
    @Order(1)
    public void initialListOfSpeakersIsEmpty() {
        given()
        .when()
            .get("/speakers")
        .then()
            .statusCode(200)
            .body("$.size()", is(0));
    }

    @Test
    @Order(2)
    public void createSpeakers() {
        given()
            .body(samples[0])
            .contentType("application/json")
        .when()
            .post("/speakers")
        .then()
            .statusCode(201)
            .header("location", startsWith("http://"))
            .header("id", Integer::parseInt, greaterThanOrEqualTo(0));

        given()
            .body(samples[1])
            .contentType("application/json")
        .when()
            .post("/speakers")
        .then()
            .statusCode(201)
            .header("location", startsWith("http://"))
            .header("id", Integer::parseInt, greaterThanOrEqualTo(0));
    }

    @Test
    @Order(3)
    public void sortingSpeakersByDefault() {
        given()
        .when()
            .get("/speakers")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(2),
                    "[0].name", is("Pablo"),
                    "[1].name", is("Noelia")
            );
    }

    @Test
    @Order(4)
    public void sortingSpeakersById() {
        given()
        .when()
            .get("/speakers?sortBy=id")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(2),
                    "[0].name", is("Pablo"),
                    "[1].name", is("Noelia")
            );
    }

    @Test
    @Order(5)
    public void sortingSpeakersByName() {
        given()
        .when()
            .get("/speakers?sortBy=name")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(2),
                    "[0].name", is("Noelia"),
                    "[1].name", is("Pablo")
            );
    }

    @Test
    @Order(6)
    public void sortingSpeakersByUnknownField() {
        given()
        .when()
            .get("/speakers?sortBy=unknown")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(2),
                    "[0].name", is("Pablo"),
                    "[1].name", is("Noelia")
            );
    }

    @Test
    @Order(7)
    public void pageSizeLimitsTheResultsCollection() {
        given()
        .when()
            .get("/speakers?pageSize=1")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(1),
                    "[0].name", is("Pablo")
            );
    }

    @Test
    @Order(8)
    public void pageIndexLimitsTheResultsCollection() {
        given()
        .when()
            .get("/speakers?pageSize=1&pageIndex=1")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(1),
                    "[0].name", is("Noelia")
            );
    }

    @Test
    @Order(9)
    public void deleteNonExistingSpeakerReturns404() {
        given()
        .when()
            .delete("/speakers/123456")
        .then()
            .statusCode(404);
    }

    @Test
    @Order(10)
    public void deleteExistingSpeakerReturns204AndRemovesItFromPersistenceLayer() {
        given()
        .when()
            .delete("/speakers/1")
        .then()
            .statusCode(204);

        given()
        .when()
            .get("/speakers")
        .then()
            .statusCode(200)
            .body(
                    "$.size()", is(1),
                    "[0].name", is("Noelia")
            );
    }

    @Test
    @Order(11)
    public void openApiSpecDocumentsGetAndPostOperations() {
        given()
            .accept("application/json")
        .when()
            .get("/q/openapi")
        .then()
            .statusCode(200)
            .body("paths.'/speakers'.get.summary", is("Retrieves the list of speakers"))
            .body("paths.'/speakers'.post.summary", is("Adds a speaker"))
            .body("paths.'/speakers'.post.responses.'201'.description", is("Entity successfully created"))
            .body("paths.'/speakers'.post.responses.'201'.headers.id.description", is("ID of the created entity"))
            .body("paths.'/speakers'.post.responses.'201'.headers.location.description", is("URI of the created entity"));
    }
}
