package com.redhat.training.mutiny;

import java.net.URI;
import java.util.List;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;

/**
 * ============================================================================
 * NIVEL 2: .onItem().invoke(...) CON FOR CLÁSICO + .replaceWithVoid()
 * ============================================================================
 * REGLA MENTAL #3:
 *   Cuando NO quieres transformar la caja en otro valor, sino ejecutar varias
 *   líneas de código (un if, un for normal, cambiar el estado de un objeto)
 *   y al final tu método retorna Uni<Void>:
 *
 *   return caja
 *       .onItem()
 *       .invoke(datos -> {
 *           // Aquí adentro escribes Java normal con ; (if, for, etc.)
 *       })
 *       .replaceWithVoid();
 *
 * REGLA MENTAL #4:
 *   Si tienes un Uni<Void> (como el que devuelve un método con .replaceWithVoid())
 *   y al terminar quieres devolver el objeto "producto" (Uni<Producto>):
 *
 *   return metodoQueDevuelveUniVoid()
 *       .onItem()
 *       .transform(vacio -> producto);   // (o .replaceWith(producto))
 */
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class Nivel2InvokeYReplace {

    // TODO N2.1: Recibes "Uni<Integer> cajaStock" y un objeto "Producto prod".
    // Usa .onItem().invoke(stock -> { ... }) para:
    //   - Si stock <= 0, poner prod.estado = "AGOTADO";
    //   - En caso contrario (else), poner prod.estado = "DISPONIBLE";
    // Y al final encadena .replaceWithVoid() para devolver Uni<Void>.
    public Uni<Void> actualizarEstadoPorStock(Uni<Integer> cajaStock, Producto prod) {
        return cajaStock.onItem().invoke(x->{

        if(x<=0){
            prod.estado = "AGOTADO";
        }else prod.estado = "DISPONIBLE";


        }).replaceWithVoid();
    }

    // TODO N2.2: Recibes "Uni<List<Integer>> cajaTemperaturas" y "EstacionClima estacion".
    // Usa .onItem().invoke(lista -> { ... }) con un ciclo FOR CLÁSICO:
    //   1. Primero pon por defecto: estacion.alertaCalor = "NORMAL";
    //   2. Recorre con: for (int temp : lista) { ... }
    //   3. Si temp > 35, pon estacion.alertaCalor = "ALTA"; y haz break; (o return;)
    // Y cierra con .replaceWithVoid().
    public Uni<Void> evaluarTemperaturasConFor(Uni<List<Integer>> cajaTemperaturas, EstacionClima estacion) {

        return cajaTemperaturas.onItem().invoke(cajas-> {

            estacion.alertaCalor = "NORMAL";

            for (Integer caja : cajas) {
                if(caja > 35 ){
                    estacion.alertaCalor = "ALTA";
                    return;
                }
            }

        }).replaceWithVoid();
    }

    // TODO N2.3: Recibes "Uni<List<Producto>> cajaProductos" y un objeto "Carrito carrito".
    // Usa .onItem().invoke(lista -> { ... }) con un ciclo FOR CLÁSICO:
    //   1. Pon carrito.total = 0.0;
    //   2. Recorre con: for (Producto p : lista) { carrito.total = carrito.total + p.precio; }
    // Y cierra con .replaceWithVoid().
    public Uni<Void> calcularTotalCarritoConFor(Uni<List<Producto>> cajaProductos, Carrito carrito) {
        return cajaProductos.onItem().invoke(productos-> {

            carrito.total = 0.0;

            for (Producto producto : productos) {

                carrito.total = carrito.total + producto.precio;
            }


        }).replaceWithVoid();
    }

    // TODO N2.4: Llama al método anterior "calcularTotalCarritoConFor(cajaProductos, carrito)"
    // (que devuelve Uni<Void>) y cuando termine transforma ese vacío en el objeto "carrito"
    // usando .onItem().transform(vacio -> carrito) (o .replaceWith(carrito)) para devolver Uni<Carrito>.
    public Uni<Carrito> calcularYDevolverCarrito(Uni<List<Producto>> cajaProductos, Carrito carrito) {
        return this.calcularTotalCarritoConFor(cajaProductos, carrito).replaceWith(carrito);
    }

    // TODO N2.5: Recibes "Uni<Producto> cajaProducto".
    // Usa .onItem().transform(p -> ...) para convertir el Producto en un Response HTTP 201 Created:
    //   Response.created(URI.create("/productos/" + p.id)).header("id", p.id).entity(p).build()
    public Uni<Response> convertirProductoAResponse201(Uni<Producto> cajaProducto) {
        return cajaProducto.onItem().transform(p -> Response.created(URI.create("/productos/"+ p.id)).header("id", p.id).entity(p).build());
    }

    // TODO N2.6: Recibes "Uni<String> cajaInestable" que puede fallar con una excepción.
    // Usa .onFailure().recoverWithItem("SISTEMA_EN_MODO_SEGURO") para que nunca falle.
    public Uni<String> recuperarSiFalla(Uni<String> cajaInestable) {
        return cajaInestable.onFailure().recoverWithItem("SISTEMA_EN_MODO_SEGURO");
    }
}
