package com.redhat.smartcity;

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
public class ObservabilityGuidedTest {

    @Test
    @DisplayName("1. OpenTelemetry properties & MDC log format configured in application.properties")
    void testOtelProperties() throws Exception {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.properties")) {
            assertNotNull(is);
            props.load(is);
        }
        assertEquals("parks-monitor", props.getProperty("quarkus.otel.service.name"));
        assertEquals("http://localhost:4317", props.getProperty("quarkus.otel.exporter.otlp.traces.endpoint"));
        String logFormat = props.getProperty("quarkus.log.console.format", "");
        assertTrue(logFormat.contains("%X{traceId}"), "Log format must contain %X{traceId}");
        assertTrue(logFormat.contains("%X{spanId}"), "Log format must contain %X{spanId}");
    }

    @Test
    @DisplayName("2. @WithSpan and @SpanAttribute present on ParkGuardService.checkParkWeather")
    void testOtelAnnotations() throws Exception {
        Method m = ParkGuardService.class.getMethod("checkParkWeather", String.class);
        WithSpan ws = m.getAnnotation(WithSpan.class);
        assertNotNull(ws, "checkParkWeather must be annotated with @WithSpan");
        assertEquals("check-park-weather", ws.value());
        SpanAttribute sa = m.getParameters()[0].getAnnotation(SpanAttribute.class);
        assertNotNull(sa, "city parameter must be annotated with @SpanAttribute");
        assertEquals("park.city", sa.value());
    }

    @Test
    @DisplayName("3. Micrometer Counter, Timer, Gauge, @Counted and @Timed appear in /q/metrics")
    void testMicrometerMetrics() {
        given().when().get("/parks/list").then().statusCode(200);
        given().when().post("/parks/Madrid/check").then().statusCode(200).body(is("CLOSED"));

        given()
        .when()
            .get("/q/metrics")
        .then()
            .statusCode(200)
            .body(containsString("parks_list_count_total"))
            .body(containsString("parks_list_timer_seconds_count"))
            .body(containsString("parks_closed_count_total"))
            .body(containsString("parks_weathercheck_timer_seconds_count"))
            .body(containsString("parks_active_alerts_gauge 2.0"));
    }
}
