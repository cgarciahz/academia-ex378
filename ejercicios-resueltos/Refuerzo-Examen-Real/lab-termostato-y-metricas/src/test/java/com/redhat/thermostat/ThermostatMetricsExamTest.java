package com.redhat.thermostat;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;
import io.smallrye.reactive.messaging.memory.InMemorySource;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ThermostatMetricsExamTest {

    @Inject
    @Any
    InMemoryConnector connector;

    @Test
    @Order(1)
    public void testThermostatProcessorConditionsAndNullFiltering() throws InterruptedException {
        InMemorySource<TemperatureReading> readings = connector.source("temperature-readings");
        InMemorySink<ThermostatAlert> alerts = connector.sink("thermostat-alerts");
        alerts.clear();

        // 1. Hot -> COOLING_HIGH
        readings.send(new TemperatureReading("ServerRoom", 32.5));
        // 2. Normal -> null (must be filtered and NOT emitted!)
        readings.send(new TemperatureReading("Lobby", 22.0));
        // 3. Cold -> HEATING_HIGH
        readings.send(new TemperatureReading("Storage", 12.0));

        awaitMessages(alerts, 2);
        Thread.sleep(300);

        assertEquals(2, alerts.received().size(), "Normal temperature (22.0) must be filtered by returning null");
        assertEquals("COOLING_HIGH", alerts.received().get(0).getPayload().action);
        assertEquals("ServerRoom", alerts.received().get(0).getPayload().room);
        assertEquals("HEATING_HIGH", alerts.received().get(1).getPayload().action);
        assertEquals("Storage", alerts.received().get(1).getPayload().room);
    }

    @Test
    @Order(2)
    public void testMicrometerCounterBuilderDescriptionAndTwoTags() {
        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("# HELP thermostat_alerts_count Total thermostat alerts fired"))
                .body(containsString("thermostat_alerts_count_total"))
                .body(containsString("room=\"ServerRoom\""))
                .body(containsString("action=\"COOLING_HIGH\""))
                .body(containsString("room=\"Storage\""))
                .body(containsString("action=\"HEATING_HIGH\""));
    }

    @Test
    @Order(3)
    public void testMessageManualAckAndTagsOf() throws InterruptedException {
        InMemorySource<Message<String>> users = connector.source("user-events");
        AtomicBoolean acked = new AtomicBoolean(false);

        Message<String> msg = Message.of("carlos", () -> {
            acked.set(true);
            return CompletableFuture.completedFuture(null);
        });

        users.send(msg);

        long deadline = System.currentTimeMillis() + Duration.ofSeconds(3).toMillis();
        while (!acked.get() && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
        assertTrue(acked.get(), "consumeUserEvent(Message<String>) must call return message.ack()");

        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("thermostat_users_count_total"))
                .body(containsString("source=\"kafka\""))
                .body(containsString("type=\"event\""));
    }

    @Test
    @Order(4)
    public void testCountedAnnotationExtraTagsAndEmitter() {
        InMemorySink<String> auditSink = connector.sink("audit-log");
        auditSink.clear();

        given()
            .when().get("/thermostat/status")
            .then()
                .statusCode(200)
                .body(equalTo("THERMOSTAT_OK"));

        given()
            .when().post("/thermostat/audit")
            .then()
                .statusCode(200)
                .body(equalTo("SENT"));

        awaitMessages(auditSink, 1);
        assertEquals("MANUAL_CHECK", auditSink.received().get(0).getPayload());

        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200)
                .body(containsString("# HELP thermostat_status_count Status endpoint hits"))
                .body(containsString("thermostat_status_count_total"))
                .body(containsString("service=\"thermostat\""))
                .body(containsString("env=\"exam\""));
    }

    private void awaitMessages(InMemorySink<?> sink, int expectedCount) {
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(5).toMillis();
        while (sink.received().size() < expectedCount && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
