package com.redhat.smartcity;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.smallrye.common.annotation.Blocking;
import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/parks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReactiveParksResource {

    private final Map<Long, Park> parks = new ConcurrentHashMap<>(Map.of(
        1L, new Park(1L, "Retiro Park", "Madrid", "OPEN"),
        2L, new Park(2L, "Central Park", "Valencia", "OPEN")
    ));

    @Inject
    ParkGuard guard;

    // TODO 7: Este método síncrono es ultra-rápido (solo devuelve un String en memoria).
    // Anótalo con @GET, @Path("/ping") y @NonBlocking para que se ejecute directamente en el Event Loop (hilo I/O):
    @GET
    @Path("/ping")
    @NonBlocking 
    @Produces(MediaType.TEXT_PLAIN)
    public String ping() {
        return "PONG-NON-BLOCKING";
    }

    // TODO 8: Este método retorna Uni<String>, por lo que Quarkus intentaría correrlo en el Event Loop,
    // PERO hace una operación bloqueante (Thread.sleep).
    // Anótalo con @GET, @Path("/slow-report") y @Blocking para que corra en un Worker Thread:
    @GET
    @Path("/slow-report")
    @Blocking 
    @Produces(MediaType.TEXT_PLAIN)
    public Uni<String> slowBlockingReport() throws InterruptedException {
        Thread.sleep(50);
        return Uni.createFrom().item("REPORT-GENERATED-ON-WORKER-THREAD");
    }

    // TODO 9: Endpoint que retorna un flujo Multi<Park> con todos los parques:
    // - Anota con @GET
    // - Retorna: Multi.createFrom().iterable(parks.values());
    @GET     
    public Multi<Park> streamAllParks() {

        return Multi.createFrom().iterable(parks.values());
    }

    // TODO 10: Endpoint POST "/{id}/weathercheck" que revisa el clima del parque usando ParkGuard:
    // - Anota con @POST y @Path("/{id}/weathercheck")
    // - Anota el parámetro con @PathParam("id")
    // - Retorna guard.checkWeatherForPark(park).onItem().transform(unused -> park);

    @POST 
    @Path("/{id}/weathercheck")
    public Uni<Park> checkWeather(@PathParam("id")Long id) {
        Park park = parks.get(id);
        if (park == null) {
            throw new NotFoundException();
        }
        return guard.checkWeatherForPark(park).onItem().transform(unused-> park);
    }

    @GET
    @Path("/summary/{city}")
    @Produces(MediaType.TEXT_PLAIN)
    public Uni<String> citySummary(@PathParam("city") String city) {
        return guard.getCityWarningSummary(city);
    }
}
