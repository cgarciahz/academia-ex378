# 🎯 Laboratorio Guiado EX378: Jakarta REST y MicroProfile OpenAPI

## 📚 ¿Dónde leer y ver este tema en tu material oficial?
* **Libro PDF ([DO378 PDF](file:///home/carlos/Documentos/Estudio%20Quarkus/DO378_Red_Hat_Cloud_native_Microservices_Development_with_Quarkus_en_3.8.pdf))**:
  * **Capítulo 2, Sección 2.3 (`Implementing REST Services with Quarkus`)**: Páginas **63–69** (explica `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE`, `@Consumes`, `@Produces`, `@PathParam`, `@QueryParam`, `Response` y OpenAPI: `@Operation`, `@APIResponse`, `@Header`, `/q/openapi` y `/q/swagger-ui`).
  * **Capítulo 2, Sección 2.4 (`Guided Exercise`)**: Páginas **70–79**.
  * **Capítulo 2, Sección 2.9 (`Lab: Developing Cloud-native Applications`)**: Páginas **106–116** (aquí viene el uso exacto de `Response.created(uri).header("id", ...)` y `@APIResponse` con `@Header`).
* **Videos en `Certificacion 2/`**:
  * `10.ch02s03 - Implementing REST Services with Quarkus.mp4`
  * `11.ch02s04 - Guided Exercise: Implementing REST Services with Quarkus.mp4`
  * `16.ch02s09 - Lab: Developing Cloud-native Applications with Quarkus.mp4`

---

## 🧠 Resumen de Anotaciones y Patrones para Memorizar

### 1. Jakarta REST (`jakarta.ws.rs.*` y `jakarta.ws.rs.core.*`)
```java
@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    // Parámetros de consulta con valor por defecto:
    @GET
    public List<Book> list(@DefaultValue("id") @QueryParam("sortBy") String sortBy) { ... }

    // Parámetros de ruta y lanzar 404 NotFoundException:
    @GET
    @Path("/{id}")
    public Book getById(@PathParam("id") Long id) {
        return store.findById(id).orElseThrow(NotFoundException::new);
        // o: throw new NotFoundException();
    }

    // POST que devuelve 201 Created + cabecera Location + cabecera personalizada "id":
    @POST
    public Response create(Book book, @Context UriInfo uriInfo) {
        Book created = store.create(book);
        URI uri = uriInfo.getAbsolutePathBuilder().path("/{id}").build(created.id);
        return Response.created(uri)
                .header("id", created.id)
                .entity(created)
                .build();
    }
}
```

### 2. MicroProfile OpenAPI (`org.eclipse.microprofile.openapi.annotations.*`)
* **En `application.properties`**:
  ```properties
  quarkus.smallrye-openapi.info-title=Library Catalog API
  quarkus.smallrye-openapi.info-version=1.2.0
  quarkus.smallrye-openapi.info-description=RESTful API for managing library books
  quarkus.swagger-ui.always-include=true
  ```
* **En los métodos REST**:
  ```java
  @Operation(summary = "Creates a new book", description = "Optional detailed description")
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
  ```

---

## 🚀 Cómo probar tu código

Completa los **7 TODOs** en [`application.properties`](src/main/resources/application.properties) y [`BookResource.java`](src/main/java/com/redhat/training/library/BookResource.java), y ejecuta:

1. **Probar solo los endpoints REST (`@GET`, `@POST`, `@PUT`, `@DELETE`, `NotFoundException`, `Response.created`)**:
   ```bash
   mvn test -Dtest=Step1RestEndpointsTest
   ```
2. **Probar solo la documentación OpenAPI (`/q/openapi` y `/q/swagger-ui`)**:
   ```bash
   mvn test -Dtest=Step2OpenApiSpecTest
   ```
3. **Probar todo junto**:
   ```bash
   mvn test
   ```
