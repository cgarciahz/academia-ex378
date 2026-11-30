package com.redhat.logistics;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// TODO 5: Configure as a Reactive REST Client:
// - Base path: "/clear"
// - configKey: "customs-api"
// - GET "/{trackingCode}" returning Uni<String>
// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
@ApplicationScoped 
@Path("/clear")
@RegisterRestClient(configKey="customs-api")
public interface CustomsClient {

    @GET 
    @Path("/{trackingCode}")
    Uni<String> checkCustoms(@PathParam("trackingCode") String trackingCode);
}
