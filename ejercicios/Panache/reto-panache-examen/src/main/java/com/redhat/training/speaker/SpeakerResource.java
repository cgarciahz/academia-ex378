package com.redhat.training.speaker;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.headers.Header;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/speakers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SpeakerResource {

    // TODO: Remove this in-memory list once Panache persistence is implemented
    //List<Speaker> speakers = new ArrayList<>();

    @GET
    // TODO: Document this operation in OpenAPI with:
    //   - summary: "Retrieves the list of speakers"
    //   - responseCode: "200"
    @Operation(summary = "Retrieves the list of speakers")
    @APIResponse(responseCode = "200")

    // TODO: Accept query parameters "sortBy" (default "id"), "pageIndex" (default "0"), and "pageSize" (default "25")
    public List<Speaker> getSpeakers(
        @QueryParam ("sortBy") @DefaultValue("id")    String sortBy,
        @QueryParam("pageIndex") @DefaultValue("0")    int pageIndex,
        @QueryParam("pageSize") @DefaultValue("25")    int pageSize
    ) {
        // TODO: Return the sorted (using filterSortBy(sortBy)) and paginated list of speakers from the database

        return Speaker.findAll(
          Sort.by(filterSortBy(sortBy))
        ).page(pageIndex,pageSize).list();

        
    }

    @POST
    // TODO: Ensure this method runs inside a database transaction
    // TODO: Document this operation in OpenAPI with:
    //   - summary: "Adds a speaker"
    //   - responseCode: "201"
    //   - description: "Entity successfully created"
    //   - header "id": description "ID of the created entity", schema implementation Integer.class
    //   - header "location": description "URI of the created entity", schema implementation String.class
    @Operation(summary = "Adds a speaker")
    @APIResponse(responseCode = "201", description = "Entity successfully created",
    headers = {

        @Header(name = "id", description = "ID of the created entity", schema = @Schema(implementation = Integer.class)),
        @Header(name = "location", description = "URI of the created entity", schema = @Schema(implementation = String.class))
    }


    )

    @Transactional 
    public Response createSpeaker(Speaker newSpeaker, @Context UriInfo uriInfo) {
        // TODO: Persist the newSpeaker in the database instead of adding it to the in-memory list
        //speakers.add(newSpeaker);

        newSpeaker.persist();

        return Response.created(generateUriForSpeaker(newSpeaker, uriInfo))
                .header("id", newSpeaker.id)
                .build();
    }

    // TODO: Implement HTTP DELETE at "/speakers/{id}" inside a transaction:
    //   - Delete the speaker by ID from the database
    //   - If the speaker did not exist, throw a standard 404 NotFoundException

    @DELETE 
    @Path("/{id}")
    @Transactional 
    public void delete(@PathParam("id") long id){

        boolean isDeleted = Speaker.deleteById(id);

        if(!isDeleted){
            throw new NotFoundException();
        }

    }

    private URI generateUriForSpeaker(Speaker speaker, UriInfo uriInfo) {
        return uriInfo.getAbsolutePathBuilder().path("/{id}").build(speaker.id);
    }

    private String filterSortBy(String sortBy) {
        if (!sortBy.equals("id") && !sortBy.equals("name")) {
            return "id";
        }
        return sortBy;
    }
}
