package com.redhat.smartcity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.smallrye.common.annotation.Blocking;
import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/parks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ParksResource {

    private final Map<Long, Park> parks = new ConcurrentHashMap<>(Map.of(
        1L, new Park(1L, "Guell Park", "Barcelona", "OPEN"),
        2L, new Park(2L, "Retiro", "Sevilla", "OPEN")
    ));

    @Inject
    ParkGuard guard;

    // TODO: Expose at GET "/parks/health" and force execution on the non-blocking I/O thread
    @GET @Path("/health")
    @NonBlocking 
    @Produces(MediaType.TEXT_PLAIN)
    public String quickCheck() {
        return "OK";
    }

    // TODO: Expose at GET "/parks/audit" and force execution on a worker thread because it calls Thread.sleep
    @GET @Path("/audit")
    @Blocking 
    @Produces(MediaType.TEXT_PLAIN)
    public Uni<String> blockingAudit() throws InterruptedException {
        Thread.sleep(30);
        return Uni.createFrom().item("AUDIT-DONE");
    }

    // TODO: Expose at GET "/parks" returning a Multi<Park> from parks.values()
    //este tuve que pedir ayuda tambien
    @GET @Path("/")
    public Multi<Park> listParks() {
        return Multi.createFrom().iterable(parks.values());
    }

    // TODO: Expose at POST "/parks/{id}/weathercheck", bind path parameter "id",
    // call guard.checkWeatherForPark(park) and transform the completion item into the updated Park object
    //este tuve que pedir ayuda
    @POST
    @Path("/{id}/weathercheck")
    public Uni<Park> checkWeather(@PathParam("id") Long id) {
        Park park = parks.get(id);     

        if (park == null) {
            throw new NotFoundException();       }


        return guard.checkWeatherForPark(park).onItem().transform(parque-> park );

    }
}
