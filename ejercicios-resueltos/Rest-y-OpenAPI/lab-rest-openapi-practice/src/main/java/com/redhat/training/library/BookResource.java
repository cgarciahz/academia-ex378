package com.redhat.training.library;

import java.net.URI;
import java.util.List;

import jakarta.enterprise.inject.Default;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PATCH;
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

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.headers.Header;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

// TODO 2: Anota la clase con:
// - @Path("/books")
// - @Produces(MediaType.APPLICATION_JSON)
// - @Consumes(MediaType.APPLICATION_JSON)
// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    @Inject
    BookStore store;

    // TODO 3: Anota el método con:
    // - @GET
    // - @Operation(summary = "Lists books", description = "Returns a paginated and sorted list of books")
    // - @APIResponse(responseCode = "200", description = "Books retrieved successfully")
    // Y anota los 3 parámetros del método con @QueryParam y @DefaultValue:
    // - sortBy: @DefaultValue("id") @QueryParam("sortBy")
    // - pageIndex: @DefaultValue("0") @QueryParam("pageIndex")
    // - pageSize: @DefaultValue("10") @QueryParam("pageSize")
    @GET 
    @Operation(summary = "Lists books", description = "Returns a paginated and sorted list of books")
    @APIResponse(responseCode = "200", description = "Books retrieved successfully")

    public List<Book> listBooks(
        @QueryParam("sortBy") @DefaultValue("id")    String sortBy,
        @QueryParam("pageIndex")  @DefaultValue("0")  int pageIndex,
       @QueryParam("pageSize")  @DefaultValue("10")   int pageSize
    ) {
        return store.findAll(sortBy, pageIndex, pageSize);
    }

    // TODO 4: Anota el método para responder a GET /books/{id}:
    // - @GET y @Path("/{id}")
    // - @Operation(summary = "Gets a book by ID")
    // - @APIResponse(responseCode = "200", description = "Book found")
    // - @APIResponse(responseCode = "404", description = "Book not found")
    // - Anota el parámetro id con @PathParam("id")
    // Dentro del método, busca en store.findById(id) y si no existe lanza: new NotFoundException()
    @GET
    @Path("/{id}")
    @Operation(summary = "Gets a book by ID")
    @APIResponse(responseCode = "200", description = "Book found")
    @APIResponse(responseCode = "404", description = "Book not found")  
    public Book getBook(@PathParam("id") Long id) {
        return store.findById(id).orElseThrow(()-> new NotFoundException());
    }

    // TODO 5: Anota el método para responder a POST /books y documentarlo en OpenAPI:
    // - @POST
    // - @Operation(summary = "Creates a new book")
    // - @APIResponse con:
    //     responseCode = "201",
    //     description = "Book created successfully",
    //     headers = {
    //         @Header(name = "id", description = "ID of the created book", schema = @Schema(implementation = Integer.class)),
    //         @Header(name = "location", description = "URI of the created book", schema = @Schema(implementation = String.class))
    //     }
    // Dentro del método:
    // 1. Guarda el libro con: Book created = store.create(book);
    // 2. Construye la URI con: URI uri = uriInfo.getAbsolutePathBuilder().path("/{id}").build(created.id);
    // 3. Retorna Response.created(uri).header("id", created.id).entity(created).build();

    @POST 
    @Operation(summary = "Creates a new book")
    @APIResponse(responseCode = "201", description = "Book created successfully", 
        headers = {
            @Header(name = "id", description = "ID of the created book", schema = @Schema(implementation = Integer.class)),
            @Header(name= "location", description = "URI of the created book", schema = @Schema(implementation = String.class))
    })
    public Response createBook(Book book, @Context UriInfo uriInfo) {

        Book created = store.create(book);
        URI uri = uriInfo.getAbsolutePathBuilder().path("/{id}").build(created.id);
        return Response.created(uri).header("id", created.id).entity(created).build();    

        
    }

    // TODO 6: Anota el método para responder a PUT /books/{id}:
    // - @PUT y @Path("/{id}")
    // - @Operation(summary = "Updates an existing book")
    // - @APIResponse(responseCode = "200", description = "Book updated")
    // - @APIResponse(responseCode = "404", description = "Book not found")
    // - Anota el parámetro id con @PathParam("id")
    // Dentro del método, llama a store.update(id, book).orElseThrow(NotFoundException::new);
    @PUT
    @Path("/{id}")
    @Operation(summary = "Updates an existing book")
    @APIResponse(responseCode = "200", description = "Book updated")
    @APIResponse(responseCode = "404", description = "Book not found")

    public Book updateBook(@PathParam("id") Long id, Book book) {
        return store.update(id, book).orElseThrow(NotFoundException::new);
    }

    // TODO 7: Anota el método para responder a DELETE /books/{id}:
    // - @DELETE y @Path("/{id}")
    // - @Operation(summary = "Deletes a book")
    // - @APIResponse(responseCode = "204", description = "Book deleted")
    // - @APIResponse(responseCode = "404", description = "Book not found")
    // - Anota el parámetro id con @PathParam("id")
    // Dentro del método: si !store.delete(id), lanza throw new NotFoundException();
    @DELETE 
    @Path("/{id}")
    @Operation(summary = "Deletes a book")
    @APIResponse(responseCode = "204", description = "Book deleted")
    @APIResponse (responseCode = "404", description = "Book not found") 
    public void deleteBook(@PathParam("id") Long id)  {
        if(!store.delete(id)){
            throw new NotFoundException();
        }

    }
}
