package com.redhat.smartcity;

import java.util.List;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;

/**
 * Simulador del servidor externo de Vuelos en "/flights"
 * (Ya listo — Tu interfaz FlightClient llamará a estos endpoints por HTTP)
 */
// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/flights")
@Produces(MediaType.APPLICATION_JSON)
public class MockFlightBackendResource {

    @GET
    @Path("/{code}")
    public FlightStatus getByCode(@PathParam("code") String code) {
        if ("ERR999".equalsIgnoreCase(code)) {
            throw new WebApplicationException("Remote server failure", 500);
        }
        if ("IB100".equalsIgnoreCase(code)) {
            return new FlightStatus("IB100", "G12", 45, "DELAYED");
        }
        return new FlightStatus(code, "A01", 0, "ON_TIME");
    }

    @GET
    @Path("/airport/{city}")
    public List<FlightStatus> getByCity(@PathParam("city") String city) {
        if ("Bogota".equalsIgnoreCase(city)) {
            return List.of(
                new FlightStatus("AV201", "B4", 50, "DELAYED"),
                new FlightStatus("AV202", "B5", 10, "ON_TIME"),
                new FlightStatus("AV203", "B6", 65, "DELAYED")
            );
        }
        return List.of(
            new FlightStatus("UX01", "C1", 5, "ON_TIME")
        );
    }
}
