package com.redhat.smartcity;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

// TODO: Expose this interface at "/warnings" and register it as a REST Client with configKey "weather-api"
// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
@Path("warnings")
@RegisterRestClient(configKey = "weather-api")
public interface WeatherService {

    // TODO: Map to HTTP GET at "/{city}", bind the path parameter "city", and return Uni<List<WeatherWarning>>
    @GET 
    @Path("/{city}")
    Uni<List<WeatherWarning>> getWarningsByCity(@PathParam("city")  String city);
}
