package com.redhat.smartcity;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;

import com.redhat.smartcity.weather.WeatherWarning;
import com.redhat.smartcity.weather.WeatherWarningLevel;
import com.redhat.smartcity.weather.WeatherWarningType;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;
import io.smallrye.reactive.messaging.memory.InMemorySource;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SmartParksExamTest {

    @Inject
    @Any
    InMemoryConnector connector;

    @Test
    @Order(1)
    public void testOpenApiAndOtelConfig() {
        given()
            .when().get("/q/openapi")
            .then()
                .statusCode(200)
                .body(containsString("Parks service API"));

        String otelName = ConfigProvider.getConfig()
            .getOptionalValue("quarkus.otel.service.name", String.class)
            .orElse("");
        assertEquals("parks-service", otelName, "quarkus.otel.service.name must be 'parks-service'");
    }

    @Test
    @Order(2)
    public void testListParksPanache() {
        given()
            .when().get("/parks")
            .then()
                .statusCode(200)
                .body("name", hasItem("Vondelpark"))
                .body("name", hasItem("Parc du Cinquantenaire"));
    }

    @Test
    @Order(3)
    public void testJwtSecurityOnUpdatePark() {
        String body = """
            {
              "id": 4,
              "name": "Parc Güell",
              "city": "Barcelona",
              "size": 550,
              "status": "OPEN"
            }
            """;

        // No token -> 401
        given()
            .contentType(ContentType.JSON)
            .body(body)
            .when().put("/parks")
            .then()
                .statusCode(401);

        // Wrong role -> 403
        String userToken = Jwt.issuer("https://example.com/issuer")
            .upn("regular-user")
            .groups("User")
            .sign();

        given()
            .auth().oauth2(userToken)
            .contentType(ContentType.JSON)
            .body(body)
            .when().put("/parks")
            .then()
                .statusCode(403);

        // Admin role -> 204
        String adminToken = Jwt.issuer("https://example.com/issuer")
            .upn("admin-user")
            .groups("Admin")
            .sign();

        given()
            .auth().oauth2(adminToken)
            .contentType(ContentType.JSON)
            .body(body)
            .when().put("/parks")
            .then()
                .statusCode(204);
    }

    @Test
    @Order(4)
    public void testRestClientWeatherCheckAndMicrometer() {
        // Park 1 is Vondelpark in Amsterdam (Mock returns Red Storm)
        given()
            .when().post("/parks/1/weathercheck")
            .then()
                .statusCode(204);

        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("parksAffected_count_total"));

        given()
            .when().get("/parks")
            .then()
                .statusCode(200)
                .body("find { it.id == 1 }.status", org.hamcrest.Matchers.equalTo("CLOSED"));
    }

    @Test
    @Order(5)
    public void testFaultToleranceFallback() {
        // Park 2 is Parc du Cinquantenaire in Brussels (Mock returns 500 -> Fallback must handle it)
        given()
            .when().post("/parks/2/weathercheck")
            .then()
                .statusCode(204);
    }

    @Test
    @Order(6)
    public void testKafkaReactiveMessagingProcessor() {
        InMemorySource<WeatherWarning> warningsSource = connector.source("weather-warnings");
        InMemorySink<List<Park>> parksSink = connector.sink("parks-under-warning");
        parksSink.clear();

        WeatherWarning warning = new WeatherWarning();
        warning.city = "Barcelona";
        warning.level = WeatherWarningLevel.Red;
        warning.type = WeatherWarningType.Storm;

        warningsSource.send(warning);

        var received = parksSink.received();
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(5).toMillis();
        while (received.isEmpty() && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            received = parksSink.received();
        }

        assertFalse(received.isEmpty(), "Expected a message on 'parks-under-warning' channel");
        List<Park> affected = received.get(0).getPayload();
        assertFalse(affected.isEmpty(), "Expected Barcelona park(s) in emitted list");
        assertEquals(Park.Status.CLOSED, affected.get(0).status, "Barcelona park should be CLOSED");
    }

    @Test
    @Order(7)
    public void testReadinessHealthCheck() {
        given()
            .when().get("/q/health/ready")
            .then()
                .statusCode(200)
                .body("status", org.hamcrest.Matchers.equalTo("UP"))
                .body("checks.name", hasItem("Parks database is ready"));
    }

    @Test
    @Order(8)
    public void testOtelWithSpanAnnotation() throws NoSuchMethodException {
        Method method = ParkGuard.class.getDeclaredMethod("checkWeatherForPark", Park.class);
        WithSpan span = method.getAnnotation(WithSpan.class);
        assertNotNull(span, "ParkGuard.checkWeatherForPark must be annotated with @WithSpan");
        assertEquals("check-weather-span", span.value(), "@WithSpan value must be 'check-weather-span'");
    }
}
