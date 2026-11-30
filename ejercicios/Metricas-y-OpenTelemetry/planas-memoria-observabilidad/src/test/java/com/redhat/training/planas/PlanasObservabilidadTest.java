package com.redhat.training.planas;

import java.lang.reflect.Method;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class PlanasObservabilidadTest {

    @Inject
    Plana1Micrometer plana1;

    @Inject
    Plana2OpenTelemetry plana2;

    @Test
    @DisplayName("Plana 1A: Counters programáticos y Gauge en /q/metrics")
    void testCountersYGauge() {
        given().when().get("/plana-metrics/visita").then().statusCode(200);
        given().when().get("/plana-metrics/visita").then().statusCode(200);
        given().when().get("/plana-metrics/alerta").then().statusCode(200);

        plana1.setTemperaturaActual(38);

        given()
        .when()
            .get("/q/metrics")
        .then()
            .statusCode(200)
            .body(containsString("plana_visitas_count_total"))
            .body(containsString("plana_alertas_count_total"))
            .body(containsString("plana_temperatura_gauge 38.0"));
    }

    @Test
    @DisplayName("Plana 1B: Timer programático (.wrap) y anotaciones @Counted / @Timed en /q/metrics")
    void testTimerYAnotaciones() {
        given().when().get("/plana-metrics/calculo").then().statusCode(200);
        given().when().get("/plana-metrics/declarativo").then().statusCode(200);

        given()
        .when()
            .get("/q/metrics")
        .then()
            .statusCode(200)
            .body(containsString("plana_calculo_timer_seconds_count"))
            .body(containsString("plana_declarativo_count_total"))
            .body(containsString("plana_declarativo_timer_seconds_count"));
    }

    @Test
    @DisplayName("Plana 2: @WithSpan y @SpanAttribute presentes en Plana2OpenTelemetry")
    void testOpenTelemetryAnnotations() throws Exception {
        assertEquals("PASO1:u99", plana2.pasoUno("u99"));
        assertEquals("PASO2:50.0", plana2.pasoDos(50.0));

        Method m1 = Plana2OpenTelemetry.class.getMethod("pasoUno", String.class);
        assertTrue(m1.isAnnotationPresent(WithSpan.class), "pasoUno debe tener @WithSpan");
        assertEquals("user.id", m1.getParameters()[0].getAnnotation(SpanAttribute.class).value());

        Method m2 = Plana2OpenTelemetry.class.getMethod("pasoDos", double.class);
        WithSpan ws2 = m2.getAnnotation(WithSpan.class);
        assertNotNull(ws2, "pasoDos debe tener @WithSpan");
        assertEquals("procesar-pago-span", ws2.value());
        assertEquals("payment.amount", m2.getParameters()[0].getAnnotation(SpanAttribute.class).value());
    }
}
