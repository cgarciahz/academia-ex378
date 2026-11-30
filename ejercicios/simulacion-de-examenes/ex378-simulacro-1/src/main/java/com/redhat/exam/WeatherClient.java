package com.redhat.exam;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// TODO 4: Configure this interface as a Reactive REST Client:
// - Base path: "/status"
// - configKey: "weather-api"
// - GET "/{city}" returning Uni<String>
// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
@Path("/status")
@RegisterRestClient(configKey="weather-api")
public interface WeatherClient {

    @GET   
    @Path("/{city}")
    Uni<String> getWeatherStatus(@PathParam("city") String city);
}
