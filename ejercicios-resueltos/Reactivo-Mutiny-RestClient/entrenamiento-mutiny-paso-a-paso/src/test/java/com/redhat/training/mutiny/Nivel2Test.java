package com.redhat.training.mutiny;

import java.util.List;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class Nivel2Test {

    @Inject
    Nivel2InvokeYReplace nivel2;

    @Test
    @DisplayName("N2.1: .onItem().invoke(...) + .replaceWithVoid() actualiza estado por stock")
    void testActualizarEstadoPorStock() {
        Producto p1 = new Producto(1L, "Laptop", 900.0, "");
        nivel2.actualizarEstadoPorStock(Uni.createFrom().item(0), p1).await().indefinitely();
        assertEquals("AGOTADO", p1.estado);

        Producto p2 = new Producto(2L, "Mouse", 25.0, "");
        nivel2.actualizarEstadoPorStock(Uni.createFrom().item(5), p2).await().indefinitely();
        assertEquals("DISPONIBLE", p2.estado);
    }

    @Test
    @DisplayName("N2.2: .onItem().invoke(...) con FOR clásico evalúa lista de temperaturas")
    void testEvaluarTemperaturasConFor() {
        EstacionClima e1 = new EstacionClima("Sevilla");
        nivel2.evaluarTemperaturasConFor(Uni.createFrom().item(List.of(22, 39, 28)), e1).await().indefinitely();
        assertEquals("ALTA", e1.alertaCalor);

        EstacionClima e2 = new EstacionClima("Bogota");
        nivel2.evaluarTemperaturasConFor(Uni.createFrom().item(List.of(15, 19, 20)), e2).await().indefinitely();
        assertEquals("NORMAL", e2.alertaCalor);
    }

    @Test
    @DisplayName("N2.3 y N2.4: Sumar precios con FOR en .invoke(...) y devolver el Carrito con .transform(vacio -> carrito)")
    void testCalcularYDevolverCarrito() {
        List<Producto> lista = List.of(
            new Producto(1L, "A", 10.5, "OK"),
            new Producto(2L, "B", 20.0, "OK"),
            new Producto(3L, "C", 9.5, "OK")
        );
        Carrito c = new Carrito();
        Carrito resultado = nivel2.calcularYDevolverCarrito(Uni.createFrom().item(lista), c).await().indefinitely();
        assertEquals(40.0, resultado.total, 0.01);
    }

    @Test
    @DisplayName("N2.5: Transformar Uni<Producto> en Uni<Response> 201 Created")
    void testConvertirProductoAResponse201() {
        Producto p = new Producto(99L, "Monitor", 200.0, "OK");
        Response resp = nivel2.convertirProductoAResponse201(Uni.createFrom().item(p)).await().indefinitely();
        assertEquals(201, resp.getStatus());
        assertEquals("99", String.valueOf(resp.getHeaderString("id")));
    }

    @Test
    @DisplayName("N2.6: .onFailure().recoverWithItem(...) rescata un Uni fallido")
    void testRecuperarSiFalla() {
        Uni<String> fallido = Uni.createFrom().failure(new RuntimeException("Boom"));
        String recuperado = nivel2.recuperarSiFalla(fallido).await().indefinitely();
        assertEquals("SISTEMA_EN_MODO_SEGURO", recuperado);
    }
}
