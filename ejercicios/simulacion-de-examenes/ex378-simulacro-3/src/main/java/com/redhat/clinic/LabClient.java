package com.redhat.clinic;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// TODO 4: Configure as a Reactive REST Client:
// - Base path: "/analyze"
// - configKey: "lab-api"
// - GET "/{recordCode}" returning Uni<String>
// MIRA: Interfaz REST Client (@RegisterRestClient). Si necesitas propagar headers entrantes
// (como Authorization JWT) o inyectar headers propios, agrega @RegisterClientHeaders(CustomHeadersFactory.class).
@Path("/analyze")
@RegisterRestClient(configKey="lab-api")
public interface LabClient {

    @GET 
    @Path("/{recordCode}")
    Uni<String> analyzeSample(@PathParam("recordCode") String recordCode);
}
