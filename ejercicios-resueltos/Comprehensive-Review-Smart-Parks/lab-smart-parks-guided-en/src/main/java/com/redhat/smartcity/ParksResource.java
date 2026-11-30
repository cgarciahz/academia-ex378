package com.redhat.smartcity;

import java.util.List;

import javax.print.attribute.standard.Media;

import io.smallrye.common.annotation.Blocking;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;

// TODO 5.1: Annotate this resource at path "/parks" producing MediaType.APPLICATION_JSON
// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/parks")
@Produces(MediaType.APPLICATION_JSON)
public class ParksResource {

    @Inject
    ParkGuard guard;

    // TODO 5.2: Expose GET endpoint with OpenAPI @Operation(summary = "List parks", description = "List all the parks registered in the system")
    // Hint: return Park.listAll();
    @GET 
    @Operation(summary = "List parks",description = "List all the parks registered in the system")
    public List<Park> list() {
        return Park.listAll();
    }

    // TODO 5.3: Expose PUT endpoint:
    // - OpenAPI @Operation(summary = "Update park", description = "Updates a single park")
    // - Restrict access to role "Admin" using @RolesAllowed
    // - Mark as @Transactional
    @PUT 
    @Operation(summary = "Update park", description = "Updates a single park")
    @RolesAllowed({"Admin"})
    @Transactional
    public void update(Park receivedPark) {
        Park.<Park>findByIdOptional(receivedPark.id)
            .ifPresentOrElse(
                park -> {
                    park.city = receivedPark.city;
                    park.name = receivedPark.name;
                    park.size = receivedPark.size;
                    park.status = receivedPark.status;
                    park.persist();
                },
                () -> {
                    throw new NotFoundException();
                }
            );
    }

    // TODO 5.4: Expose POST endpoint at "/{id}/weathercheck"
    // - OpenAPI @Operation(summary = "Weather check", description = "Starts a new weather check")
    // - Mark as @Transactional
    // - Bind @PathParam("id") Long id
    @POST 
    @Path("/{id}/weathercheck")
    @Operation(summary = "Weather check", description = "Starts a new weather check")
    @Blocking
    @Transactional
    public Uni<Void> checkWeather(@PathParam("id") Long id) {
        return Park.<Park>findByIdOptional(id)
            .map(guard::checkWeatherForPark)
            .orElseThrow(NotFoundException::new);
    }
}
