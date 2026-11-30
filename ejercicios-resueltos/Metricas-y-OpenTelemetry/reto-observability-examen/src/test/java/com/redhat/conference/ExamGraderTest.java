package com.redhat.conference;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Properties;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class ExamGraderTest {

    @Test
    @DisplayName("1. OpenTelemetry properties and console MDC log format are configured")
    void testOtelConfiguration() throws Exception {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.properties")) {
            assertNotNull(is);
            props.load(is);
        }
        assertEquals("conference-sessions", props.getProperty("quarkus.otel.service.name"));
        assertEquals("http://localhost:4317", props.getProperty("quarkus.otel.exporter.otlp.traces.endpoint"));
        String fmt = props.getProperty("quarkus.log.console.format", "");
        assertTrue(fmt.contains("%X{traceId}"));
        assertTrue(fmt.contains("%X{parentId}"));
        assertTrue(fmt.contains("%X{spanId}"));
        assertTrue(fmt.contains("%X{sampled}"));
    }

    @Test
    @DisplayName("2. @WithSpan and @SpanAttribute are present on SessionMetricsService.registerAttendee")
    void testOtelSpanAnnotations() throws Exception {
        Method m = SessionMetricsService.class.getMethod("registerAttendee", String.class);
        WithSpan ws = m.getAnnotation(WithSpan.class);
        assertNotNull(ws, "registerAttendee must have @WithSpan");
        assertEquals("register-attendee-span", ws.value());
        SpanAttribute sa = m.getParameters()[0].getAnnotation(SpanAttribute.class);
        assertNotNull(sa, "sessionCode parameter must have @SpanAttribute");
        assertEquals("session.code", sa.value());
    }

    @Test
    @DisplayName("3. Micrometer Counter, Timer, Gauge, @Counted and @Timed are exposed at /q/metrics")
    void testAllMicrometerMetrics() {
        given().when().get("/conference/catalog").then().statusCode(200).body(is("EX378-TRACK"));
        given().when().post("/conference/register/DO378").then().statusCode(200).body(is("REGISTERED:DO378"));

        given()
        .when()
            .get("/q/metrics")
        .then()
            .statusCode(200)
            .body(containsString("conference_catalog_count_total"))
            .body(containsString("conference_catalog_timer_seconds_count"))
            .body(containsString("conference_registrations_count_total"))
            .body(containsString("conference_register_timer_seconds_count"))
            .body(containsString("conference_registrations_gauge 1.0"));
    }
}
