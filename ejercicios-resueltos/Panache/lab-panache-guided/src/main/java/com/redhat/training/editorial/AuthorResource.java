package com.redhat.training.editorial;

import java.net.URI;
import java.util.List;

import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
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
@Path("/authors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthorResource {

    // TODO 3: Completa el método GET /authors para listar con ordenamiento y paginación de Panache:
    // - Anota los 3 parámetros con @QueryParam y @DefaultValue:
    //     sortBy (default "id"), pageIndex (default "0"), pageSize (default "25")
    // - Retorna:
    //     Author.findAll(Sort.by(filterSortBy(sortBy))).page(pageIndex, pageSize).list();
    @GET
    public List<Author> listAuthors(
        @QueryParam("sortBy")  @DefaultValue("id")   String sortBy,
        @QueryParam("pageIndex")    @DefaultValue("0") int pageIndex,
        @QueryParam("pageSize") @DefaultValue("25")   int pageSize
    ) {
        return Author.findAll(Sort.by(filterSortBy(sortBy))).page(pageIndex, pageSize).list();
    }

    // TODO 4: Completa el método GET /authors/{id} usando findByIdOptional de Panache:
    // - Anota con @GET y @Path("/{id}")
    // - Anota el parámetro con @PathParam("id")
    // - Retorna:
    //     Author.<Author>findByIdOptional(id).orElseThrow(NotFoundException::new);
    @GET 
    @Path("{id}")
    public Author getAuthor(@PathParam("id") Long id) {
        return Author.<Author>findByIdOptional(id).orElseThrow(NotFoundException::new);
    }

    // TODO 5: Completa el método POST /authors para guardar el Author (y sus Articles en cascada):
    // - Anota con @POST y @Transactional (¡sin @Transactional, persist() lanza TransactionRequiredException!)
    // - Llama a: newAuthor.persist();
    // - Retorna:
    //     Response.created(generateUri(newAuthor, uriInfo)).header("id", newAuthor.id).entity(newAuthor).build();
    
    @POST
    @Transactional
    public Response createAuthor(Author newAuthor, @Context UriInfo uriInfo) {
        
        newAuthor.persist();



        return Response.created(generateUri(newAuthor, uriInfo)).header("id", newAuthor.id).entity(newAuthor).build();
    }

    // TODO 6: Completa el método PUT /authors/{id} para actualizar un Author existente:
    // - Anota con @PUT, @Path("/{id}") y @Transactional
    // - Anota el parámetro id con @PathParam("id")
    // - Busca la entidad con:
    //     Author entity = Author.<Author>findByIdOptional(id).orElseThrow(NotFoundException::new);
    // - Actualiza sus campos:
    //     entity.name = updated.name;
    //     entity.department = updated.department;
    // - Retorna entity (Hibernate hace el UPDATE automáticamente al cerrar @Transactional)

    @PUT
    @Path("/{id}")
    @Transactional
    public Author updateAuthor(@PathParam("id") Long id, Author updated) {
        Author autor = Author.<Author>findByIdOptional(id).orElseThrow(NotFoundException::new);

        autor.name = updated.name;
        autor.department = updated.department;
        return autor;
    }

    // TODO 7: Completa el método DELETE /authors/{id} usando deleteById de Panache:
    // - Anota con @DELETE, @Path("/{id}") y @Transactional
    // - Anota el parámetro id con @PathParam("id")
    // - Si !Author.deleteById(id), lanza: throw new NotFoundException();
    @DELETE 
    @Path("/{id}")
    @Transactional 
    public void deleteAuthor(@PathParam("id") Long id) {

        if(!Author.deleteById(id)){
           throw new NotFoundException();     
        }

    }

    private URI generateUri(Author author, UriInfo uriInfo) {
        return uriInfo.getAbsolutePathBuilder().path("/{id}").build(author.id);
    }

    private String filterSortBy(String sortBy) {
        if (!"id".equals(sortBy) && !"name".equals(sortBy)) {
            return "id";
        }
        return sortBy;
    }
}
