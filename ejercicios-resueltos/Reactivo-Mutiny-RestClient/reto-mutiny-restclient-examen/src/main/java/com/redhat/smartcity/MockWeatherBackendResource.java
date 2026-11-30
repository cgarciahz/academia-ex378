package com.redhat.smartcity;

import java.util.List;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/warnings")
@Produces(MediaType.APPLICATION_JSON)
public class MockWeatherBackendResource {

    @GET
    @Path("/{city}")
    public List<WeatherWarning> getWarnings(@PathParam("city") String city) {
        if ("Barcelona".equalsIgnoreCase(city)) {
            return List.of(new WeatherWarning("Barcelona", "Red", "Storm"));
        }
        return List.of();
    }
}
