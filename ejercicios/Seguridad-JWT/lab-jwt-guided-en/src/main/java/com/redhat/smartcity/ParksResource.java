package com.redhat.smartcity;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;

// MIRA: Acá se usa @RequestScoped porque esta clase maneja contexto/identidad por petición HTTP
// (por ejemplo JsonWebToken, @Claim o SecurityContext); cada request recibe su propia instancia.
@Path("/parks")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ParksResource {

    private static final Map<Long, Park> PARKS = new ConcurrentHashMap<>(Map.of(
        1L, new Park(1L, "Retiro", "Madrid", "OPEN"),
        2L, new Park(2L, "Guell", "Barcelona", "OPEN")
    ));

    // TODO 4: Inject the current caller's JsonWebToken so endpoints can read jwt.getName() and jwt.getClaim(...)
    // Hint: @Inject JsonWebToken jwt;
    @Inject 
    JsonWebToken jwt;

    // TODO 5: Allow public access (even without a JWT token) to GET /parks
    // Hint: @PermitAll
    @PermitAll
    @GET
    public Collection<Park> listParks() {
        return PARKS.values();
    }

    // TODO 6: Restrict PUT /parks/{id} so ONLY callers with the "Admin" role can update a park.
    // Inside the method, update the park's status and return it, or throw NotFoundException if missing.
    // Hint: @RolesAllowed("Admin")
    @RolesAllowed({"Admin"})
    @PUT
    @Path("/{id}")
    public Park updatePark(@PathParam("id") Long id, Park updated) {
        Park existing = PARKS.get(id);
        if (existing == null) {
            throw new NotFoundException();
        }
        existing.status = updated.status;
        return existing;
    }

    // TODO 7: Restrict GET /parks/badge-info so callers with EITHER "Admin" OR "Ranger" role can access it.
    // Return the string: jwt.getName() + ":" + jwt.getClaim("badge")
    // Hint: @RolesAllowed({ "Admin", "Ranger" })
    @GET
    @Path("/badge-info")
    @Produces(MediaType.TEXT_PLAIN)
    @RolesAllowed({"Admin", "Ranger"})
    public String getBadgeInfo() {
        return jwt.getName() + ":"+jwt.getClaim("badge");
    }

    // TODO 8: Deny access to DELETE /parks/{id} for ALL users (even Admins).
    // Hint: @DenyAll
    @DenyAll 
    @DELETE
    @Path("/{id}")
    public void deletePark(@PathParam("id") Long id) {
        PARKS.remove(id);
    }
}
