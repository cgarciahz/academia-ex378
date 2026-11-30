package com.redhat.training.courses;

import java.net.URI;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.headers.Header;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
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

// TODO: Expose this resource at "/courses" and configure it to consume and produce JSON
// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/courses") 
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CourseResource {

    @Inject
    CourseStore store;

    // TODO: Handle HTTP GET requests to "/courses"
    // TODO: Document this operation in OpenAPI with summary "Retrieves the list of courses" and response code "200"
    // TODO: Bind the query parameters "sortBy" (default "id"), "pageIndex" (default "0"), and "pageSize" (default "20")
    @GET
    @Operation(summary = "Retrieves the list of courses")
    @APIResponse(responseCode = "200")

    public List<Course> listCourses(
        @QueryParam("sortBy") @DefaultValue("id")   String sortBy,
        @QueryParam("pageIndex") @DefaultValue("0")   int pageIndex,
        @QueryParam("pageSize")    @DefaultValue("20") int pageSize
    ) {
        return store.findAll(sortBy, pageIndex, pageSize);
    }

    // TODO: Handle HTTP GET requests to "/courses/{id}"
    // TODO: Document this operation in OpenAPI with summary "Retrieves a single course"
    // TODO: Bind the path parameter "id" and return the course, or throw a standard 404 exception if not found
    @GET 
    @Path("/{id}")
    @Operation (summary = "Retrieves a single course")
    public Course getCourse(@PathParam("id") Long id) {
        return store.findById(id).orElseThrow(NotFoundException::new);
    }

    // TODO: Handle HTTP POST requests to "/courses"
    // TODO: Document this operation in OpenAPI with:
    //   - summary: "Registers a new course"
    //   - response code: "201"
    //   - response description: "Course successfully registered"
    //   - response header "id": description "ID of the created course", schema implementation Integer.class
    //   - response header "location": description "URI of the created course", schema implementation String.class
    // TODO: Store the course and return a 201 Created Response containing:
    //   - the "Location" header pointing to "/courses/{id}"
    //   - the custom header "id" with the new course ID
    //   - the created Course entity in the response body
    @POST 
    @Operation(summary = "Registers a new course")
    @APIResponse(responseCode = "201", description = "Course successfully registered",
        headers = {
               @Header(name="id", description = "ID of the created course",schema = @Schema(implementation = Integer.class)),
               @Header(name="location", description = "URI of the created course", schema = @Schema(implementation = String.class))
        }

    )
    public Response createCourse(Course newCourse, @Context UriInfo uriInfo) {
        
        Course course = store.create(newCourse);

        URI uri = uriInfo.getAbsolutePathBuilder().path("/{id}").build(course.id);
        
        return Response.created(uri).header("id", course.id).entity(course).build();
    }

    // TODO: Handle HTTP PUT requests to "/courses/{id}"
    // TODO: Document this operation in OpenAPI with summary "Updates an existing course"
    // TODO: Bind the path parameter "id", update the course in the store, or throw a standard 404 exception if not found
    @PUT 
    @Path("/{id}")
    @Operation(summary = "Updates an existing course")    
    public Course updateCourse(@PathParam("id") Long id, Course course) {
        
        return store.update(id, course).orElseThrow(NotFoundException::new );
        
        
    }

    // TODO: Handle HTTP DELETE requests to "/courses/{id}"
    // TODO: Document this operation in OpenAPI with summary "Removes a course"
    // TODO: Bind the path parameter "id", delete the course from the store, or throw a standard 404 exception if not found

    @DELETE 
    @Operation(summary = "Removes a course")
    @Path ("/{id}")
    public void deleteCourse(@PathParam("id") Long id) {

        if(!store.delete(id)){
            throw new NotFoundException();
        }

    }
}
