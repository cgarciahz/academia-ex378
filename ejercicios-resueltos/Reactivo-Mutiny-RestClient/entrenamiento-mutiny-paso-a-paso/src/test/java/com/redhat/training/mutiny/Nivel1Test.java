package com.redhat.training.mutiny;

import java.util.List;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class Nivel1Test {

    @Inject
    Nivel1CajasBasicas nivel1;

    @Test
    @DisplayName("N1.1 y N1.2: Crear Uni con item() y voidItem()")
    void testCrearUnis() {
        assertEquals("Hola Carlos", nivel1.saludar("Carlos").await().indefinitely());
        assertNull(nivel1.confirmarOperacionVacia().await().indefinitely());
    }

    @Test
    @DisplayName("N1.3: Crear Multi desde una Lista con Multi.createFrom().iterable(lista)")
    void testCrearMultiDesdeLista() {
        List<String> resultado = nivel1.convertirListaAMulti(List.of("Manzana", "Pera", "Uva"))
                .subscribe().asStream().toList();
        assertEquals(List.of("Manzana", "Pera", "Uva"), resultado);
    }

    @Test
    @DisplayName("N1.4 y N1.5: Transformar contenido de Uni con .onItem().transform(...)")
    void testTransformarUni() {
        Integer num = nivel1.multiplicarPorDiez(Uni.createFrom().item(7)).await().indefinitely();
        assertEquals(70, num);

        Producto p = new Producto(1L, "teclado mecanico", 50.0, "OK");
        String nombreMayus = nivel1.extraerNombreEnMayusculas(Uni.createFrom().item(p)).await().indefinitely();
        assertEquals("TECLADO MECANICO", nombreMayus);
    }

    @Test
    @DisplayName("N1.6: Transformar cada elemento de un Multi con .onItem().transform(...)")
    void testTransformarMulti() {
        List<Integer> preciosConImpuesto = nivel1.sumarImpuestoACadaPrecio(Multi.createFrom().items(10, 20, 30))
                .subscribe().asStream().toList();
        assertEquals(List.of(15, 25, 35), preciosConImpuesto);
    }
}
