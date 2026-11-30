package com.redhat.smartcity;

import java.util.List;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// TODO 1: Anota esta interfaz para convertirla en un REST Client reactivo:
// - Ruta base: @Path("/warnings")
// - Registro del cliente: @RegisterRestClient(configKey = "weather-api")
// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
@Path("/warnings")
@RegisterRestClient(configKey = "weather-api")
public interface WeatherClient {

    // TODO 2: Anota este método para que haga un GET a "/{city}" y enlace el parámetro "city":
    // - @GET
    // - @Path("/{city}")
    // - @PathParam("city") sobre String city
    // ¡Observa cómo devuelve Uni<List<WeatherWarning>> en vez de List<WeatherWarning>!

    @GET 
    @Path("/{city}")    
    Uni<List<WeatherWarning>> getWarningsByCity(@PathParam("city") String city);
}
