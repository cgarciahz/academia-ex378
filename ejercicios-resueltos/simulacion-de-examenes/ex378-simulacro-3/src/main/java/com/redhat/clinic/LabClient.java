package com.redhat.clinic;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// MIRA: @RegisterClientHeaders(CustomHeadersFactory.class) propaga/agrega headers HTTP
// (por ejemplo Authorization y X-Clinic-Source) en cada llamada saliente de este REST Client.
@Path("/analyze")
@RegisterRestClient(configKey = "lab-api")
@RegisterClientHeaders(CustomHeadersFactory.class)
public interface LabClient {

    @GET
    @Path("/{recordCode}")
    Uni<String> analyzeSample(@PathParam("recordCode") String recordCode);
}
