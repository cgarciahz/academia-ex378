package com.redhat.training.speaker;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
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

    // TODO 6: Elimina esta lista en memoria "speakers" una vez implementes Panache
    List<Speaker> speakers = new ArrayList<>();

    @GET
    // TODO 7: Documenta este endpoint en OpenAPI con:
    //   - summary: "Retrieves the list of speakers"
    //   - responseCode: "200"
    // TODO 8: Enlaza los 3 parámetros de consulta (Query Params) con sus valores por defecto:
    //   - sortBy (default "id")
    //   - pageIndex (default "0")
    //   - pageSize (default "25")
    // Y retorna la consulta Panache ordenada con Sort.by(filterSortBy(sortBy)) y paginada con .page(pageIndex, pageSize).list()
    public List<Speaker> getSpeakers(
            String sortBy,
            int pageIndex,
            int pageSize
    ) {
        return speakers;
    }

    @POST
    // TODO 9: Ejecuta este método dentro de una transacción (@Transactional) y documéntalo en OpenAPI con:
    //   - summary: "Adds a speaker"
    //   - responseCode: "201"
    //   - description: "Entity successfully created"
    //   - header "id": description "ID of the created entity", schema implementation Integer.class
    //   - header "location": description "URI of the created entity", schema implementation String.class
    public Response createSpeaker(Speaker newSpeaker, @Context UriInfo uriInfo) {
        // TODO 10: Reemplaza speakers.add(newSpeaker) para guardar newSpeaker en la base de datos con Panache
        speakers.add(newSpeaker);

        return Response.created(generateUriForSpeaker(newSpeaker, uriInfo))
                .header("id", newSpeaker.id)
                .build();
    }

    // TODO 11: Implementa el método HTTP DELETE en la sub-ruta "/{id}" dentro de una transacción:
    //   - Recibe el parámetro de ruta "id" (Long)
    //   - Borra el Speaker por su ID usando Panache; si no existía (retorna false), lanza NotFoundException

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
