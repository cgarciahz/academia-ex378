package com.redhat.smartcity;

import java.util.function.Supplier;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/parks")
@Produces(MediaType.TEXT_PLAIN)
public class ParksMonitorResource {

    @Inject
    ParkGuardService guard;

    @Inject
    MeterRegistry registry;

    // TODO 7: Annotate GET /parks/list declaratively with Micrometer:
    //   - @Counted(value = "parks.list.count")
    //   - @Timed(value = "parks.list.timer")
    @GET
    @Path("/list")
    @Counted("parks.list.count")
    @Timed("parks.list.timer")
    public String listParks() {
        return "Retiro,Guell";
    }

    // TODO 8: Wrap guard.checkParkWeather(city) inside a programmatic Micrometer Timer named "parks.weathercheck.timer"
    // Hint: return registry.timer("parks.weathercheck.timer").wrap((Supplier<String>) () -> guard.checkParkWeather(city)).get();
    @POST
    @Path("/{city}/check")    
    public String checkPark(@PathParam("city") String city) {

        String respuesta = registry.timer("parks.weathercheck.timer").wrap((Supplier<String>) () -> guard.checkParkWeather(city)).get();


        return respuesta;
    }
}
