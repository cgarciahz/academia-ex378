package com.redhat.training.mutiny;

import java.util.List;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * ============================================================================
 * NIVEL 1: CREAR CAJAS (Uni y Multi) Y TRANSFORMARLAS (.onItem().transform)
 * ============================================================================
 * REGLA MENTAL #1:
 *   - Empaquetar 1 dato en un Uni:      Uni.createFrom().item(dato)
 *   - Empaquetar un vacío en un Uni:    Uni.createFrom().voidItem()
 *   - Empaquetar una Lista en un Multi: Multi.createFrom().iterable(lista)
 *
 * REGLA MENTAL #2:
 *   - Cambiar lo que hay dentro de la caja por otra cosa:
 *     caja.onItem().transform(x -> nuevoValor)
 *     (¡Sin llaves {} y sin la palabra return adentro del paréntesis!)
 */
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class Nivel1CajasBasicas {

    // TODO N1.1: Empaqueta el texto "Hola " + nombre dentro de un Uni<String>
    // Pista: return Uni.createFrom().item(...);
    public Uni<String> saludar(String nombre) {

        return Uni.createFrom().item("Hola "+nombre);
        //return Uni.createFrom().item(nombre).onItem().transform(item->"Hola "+item);

        
    }

    // TODO N1.2: Devuelve un Uni<Void> vacío
    // Pista: return Uni.createFrom().voidItem();
    public Uni<Void> confirmarOperacionVacia() {
        return Uni.createFrom().voidItem();
    }

    // TODO N1.3: Convierte la lista "List<String> frutas" en una tubería Multi<String>
    // Pista: return Multi.createFrom().iterable(...);
    public Multi<String> convertirListaAMulti(List<String> frutas) {
        return Multi.createFrom().iterable(frutas);
    }

    // TODO N1.4: Tienes una caja "Uni<Integer> cajaNumero".
    // Ábrela con .onItem().transform(...) y multiplica el número por 10.
    // Ejemplo de estructura: return cajaNumero.onItem().transform(n -> ...);
    public Uni<Integer> multiplicarPorDiez(Uni<Integer> cajaNumero) {
        return cajaNumero.onItem().transform(numero-> numero*10);
    }

    // TODO N1.5: Tienes una caja "Uni<Producto> cajaProducto".
    // Ábrela con .onItem().transform(...) y devuelve únicamente el nombre del producto (p.nombre) en mayúsculas (p.nombre.toUpperCase()).
    public Uni<String> extraerNombreEnMayusculas(Uni<Producto> cajaProducto) {
        return cajaProducto.onItem().transform(caja -> caja.nombre.toUpperCase());
    }

    // TODO N1.6: Tienes una tubería "Multi<Integer> tuberiaPrecios".
    // Usa .onItem().transform(...) para sumarle 5 a cada precio que pase por la tubería.
    public Multi<Integer> sumarImpuestoACadaPrecio(Multi<Integer> tuberiaPrecios) {
        return tuberiaPrecios.onItem().transform(p-> p+5);
    }
}
