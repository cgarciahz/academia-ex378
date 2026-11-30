package com.redhat.smartcity;

import java.util.List;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// TODO 11: Anota esta segunda interfaz de cliente REST reactivo:
// - Ruta base: @Path("/flights")
// - Registro del cliente con configKey = "flight-api"
@Path("/flights")
@RegisterRestClient(configKey = "flight-api")

// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
public interface FlightClient {

    // TODO 11.1: Mapea este método a GET "/{code}" y enlaza el parámetro "code" con @PathParam("code")
    @GET
    @Path("/{code}")
    Uni<FlightStatus> getStatusByCode(@PathParam("code") String code);

    // TODO 11.2: Mapea este método a GET "/airport/{city}" y enlaza el parámetro "city" con @PathParam("city")
    @GET 
    @Path("/airport/{city}")
    Uni<List<FlightStatus>> getFlightsByCity(@PathParam("city") String city);
}

