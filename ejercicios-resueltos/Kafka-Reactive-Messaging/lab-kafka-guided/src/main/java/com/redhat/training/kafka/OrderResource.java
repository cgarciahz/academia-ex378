package com.redhat.training.kafka;

import java.net.URI;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    // TODO 3: Inyecta el Emitter para el canal "orders-out":
    //   @Inject (opcional pero recomendado)
    //   @Channel("orders-out")
    //   Emitter<OrderCreated> orderEmitter;
    @Inject 
    @Channel("orders-out")
    Emitter<OrderCreated> orderEmitter;

    @POST
    public Response createOrder(OrderCreated order) {
        // TODO 4: Envía el evento "order" al canal usando orderEmitter.send(order);
        // y retorna Response.created(URI.create("/orders/" + order.orderId)).entity(order).build();

        orderEmitter.send(order);

        return Response.created(URI.create("/orders/" + order.orderId)).entity(order).build();
        
    }
}
