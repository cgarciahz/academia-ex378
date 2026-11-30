package com.redhat.training;

import java.net.URI;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;



// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/speakers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpeakerResource {

    // TODO: Bind this Emitter to the outgoing channel "new-speakers-out"
    @Channel("new-speakers-out")
    Emitter<SpeakerWasCreated> emitter;

    @POST
    public Response create(SpeakerWasCreated speaker) {
        
        // TODO: Send the speaker event through the emitter and return a 201 Created Response with URI "/speakers/" + speaker.id

        emitter.send(speaker);

        return Response.created(URI.create("/speakers/"+speaker.id)).entity(speaker).build();
    }
}
