package com.redhat.smartcity.weather;

import java.util.List;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// TODO 3: Configure this interface as a Reactive REST Client:
// - Base path: "/warnings"
// - Register as REST Client with configKey = "weather-api"
// - Add GET method at "/{city}" returning Uni<List<WeatherWarning>> for @PathParam("city") String city

// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
@RegisterRestClient(configKey = "weather-api")
@Path("/warnings")
public interface WeatherService {


    @GET 
    @Path("/{city}")
    Uni<List<WeatherWarning>> getWarningsByCity(@PathParam("city")  String city);
}
