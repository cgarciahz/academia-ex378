# ✅ Solución de Referencia — `lab-rest-openapi-practice`

## 1. `src/main/resources/application.properties`
```properties
quarkus.smallrye-openapi.info-title=Library Catalog API
quarkus.smallrye-openapi.info-version=1.2.0
quarkus.smallrye-openapi.info-description=RESTful API for managing library books
quarkus.swagger-ui.always-include=true
```

## 2. `src/main/java/com/redhat/training/library/BookResource.java`
```java
package com.redhat.training.library;

import java.net.URI;
import java.util.List;

import jakarta.inject.Inject;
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

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.headers.Header;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    @Inject
    BookStore store;

    @GET
    @Operation(summary = "Lists books", description = "Returns a paginated and sorted list of books")
    @APIResponse(responseCode = "200", description = "Books retrieved successfully")
    public List<Book> listBooks(
            @DefaultValue("id") @QueryParam("sortBy") String sortBy,
            @DefaultValue("0") @QueryParam("pageIndex") int pageIndex,
            @DefaultValue("10") @QueryParam("pageSize") int pageSize
    ) {
        return store.findAll(sortBy, pageIndex, pageSize);
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Gets a book by ID")
    @APIResponse(responseCode = "200", description = "Book found")
    @APIResponse(responseCode = "404", description = "Book not found")
    public Book getBook(@PathParam("id") Long id) {
        return store.findById(id).orElseThrow(NotFoundException::new);
    }

    @POST
    @Operation(summary = "Creates a new book")
    @APIResponse(
            responseCode = "201",
            description = "Book created successfully",
            headers = {
                    @Header(
                            name = "id",
                            description = "ID of the created book",
                            schema = @Schema(implementation = Integer.class)
                    ),
                    @Header(
                            name = "location",
                            description = "URI of the created book",
                            schema = @Schema(implementation = String.class)
                    )
            }
    )
    public Response createBook(Book book, @Context UriInfo uriInfo) {
        Book created = store.create(book);
        URI uri = uriInfo.getAbsolutePathBuilder().path("/{id}").build(created.id);
        return Response.created(uri)
                .header("id", created.id)
                .entity(created)
                .build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Updates an existing book")
    @APIResponse(responseCode = "200", description = "Book updated")
    @APIResponse(responseCode = "404", description = "Book not found")
    public Book updateBook(@PathParam("id") Long id, Book book) {
        return store.update(id, book).orElseThrow(NotFoundException::new);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Deletes a book")
    @APIResponse(responseCode = "204", description = "Book deleted")
    @APIResponse(responseCode = "404", description = "Book not found")
    public void deleteBook(@PathParam("id") Long id) {
        if (!store.delete(id)) {
            throw new NotFoundException();
        }
    }
}
```
