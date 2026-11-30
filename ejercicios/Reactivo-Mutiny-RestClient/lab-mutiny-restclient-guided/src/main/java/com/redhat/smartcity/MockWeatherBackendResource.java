package com.redhat.smartcity;

import java.util.List;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Simulador del servidor externo de Clima en "/warnings/{city}"
 * (Ya listo — Tu interfaz WeatherClient llamará a este endpoint por HTTP)
 */
// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/warnings")
@Produces(MediaType.APPLICATION_JSON)
public class MockWeatherBackendResource {

    @GET
    @Path("/{city}")
    public List<WeatherWarning> getWarnings(@PathParam("city") String city) {
        if ("Madrid".equalsIgnoreCase(city)) {
            return List.of(
                new WeatherWarning("Madrid", "Red", "Storm"),
                new WeatherWarning("Madrid", "Orange", "Wind")
            );
        }
        return List.of();
    }
}
