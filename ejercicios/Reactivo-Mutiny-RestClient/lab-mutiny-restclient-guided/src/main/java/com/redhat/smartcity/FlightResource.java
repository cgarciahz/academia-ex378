package com.redhat.smartcity;

import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/control")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FlightResource {

    @Inject
    FlightControlService service;

    // TODO 18: Practica Multi<String> + .onItem().transform(...):
    // En un Multi<T>, .onItem().transform(...) transforma CADA elemento que pasa por la tubería.
    // - Anota el método con @GET, @Path("/gates") y @NonBlocking
    // - Crea un Multi con Multi.createFrom().items("a1", "b2", "c3")
    // - Encadena .onItem().transform(g -> g.toUpperCase()) para devolver ["A1", "B2", "C3"]
    @GET
    @Path("/gates")
    @NonBlocking
    public Multi<String> listGatesUpper() {

        Multi<String> cadenaMayus = Multi.createFrom().items("a1", "b2", "c3");
        return cadenaMayus.onItem().transform(item -> item.toUpperCase());


    }

    // TODO 19: Anota con @GET y @Path("/flights/{code}/delay"), enlaza @PathParam("code")
    // y retorna service.getFlightDelayMinutes(code)
    @GET 
    @Path("/flights/{code}/delay")
    @Produces(MediaType.TEXT_PLAIN)
    public Uni<Integer> getDelay(@PathParam("code") String code) {
        return service.getFlightDelayMinutes(code);
    }

    // TODO 20: Anota con @POST y @Path("/tickets/{code}"), enlaza @PathParam("code")
    // y retorna service.registerFlightTicket(code)
    @POST 
    @Path("/tickets/{code}")
    public Uni<Response> createTicket(@PathParam("code") String code) {

        return service.registerFlightTicket(code);
    }

    // TODO 21: Anota con @POST y @Path("/board/audit"):
    // - Llama a service.auditAirportDelays(board) (que retorna Uni<Void>)
    // - Encadena .onItem().transform(unused -> board) (o .replaceWith(board)) para devolver Uni<AirportBoard>
    @POST 
    @Path("/board/audit")
    public Uni<AirportBoard> auditBoard(AirportBoard board) {
        return service.auditAirportDelays(board).replaceWith(board);
    }

    // TODO 22: Anota con @GET y @Path("/flights/{code}/safe"), enlaza @PathParam("code")
    // y retorna service.getStatusSafe(code)
    @GET
    @Path("/flights/{code}/safe")
    public Uni<FlightStatus> getSafeFlightStatus(@PathParam("code") String code) {

        return service.getStatusSafe(code);
    }
}
