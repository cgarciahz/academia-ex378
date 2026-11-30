package com.redhat.training.security;

import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;

import io.smallrye.jwt.build.Jwt;

// MIRA: Acá se usa @RequestScoped porque esta clase maneja contexto/identidad por petición HTTP
// (por ejemplo JsonWebToken, @Claim o SecurityContext); cada request recibe su propia instancia.
@Path("/conference")
@RequestScoped
@Produces(MediaType.TEXT_PLAIN)
public class ParksSecureResource {

    // TODO 3: Inject the caller's JWT token
    @Inject 
    JsonWebToken jwt;

    // TODO 4: Allow public access to GET /conference/catalog without requiring authentication
    @GET
    @Path("/catalog")
    @PermitAll 
    public String publicCatalog() {
        return "PUBLIC_CATALOG";
    }

    // TODO 5: Restrict PUT /conference/admin-settings to callers with role "Admin"
    // Return: "UPDATED_BY:" + jwt.getName() + ":" + jwt.getClaim("department")
    @PUT
    @Path("/admin-settings")
    @RolesAllowed("Admin")
    public String updateAdminSettings() {
        return "UPDATED_BY:" + jwt.getName() + ":" + jwt.getClaim("department");
    }

    // TODO 6: Restrict GET /conference/sessions to callers with role "Admin" or "Speaker"
    // Return: "SESSIONS_FOR:" + jwt.getSubject()
    @GET
    @Path("/sessions")
    @RolesAllowed({"Admin", "Speaker"})
    public String listSessions() {
        return "SESSIONS_FOR:" + jwt.getSubject();
    }

    // TODO 7: Deny access to GET /conference/legacy-wipe for all callers regardless of role
    @GET
    @Path("/legacy-wipe")
    @DenyAll
    public String legacyWipe() {
        return "SHOULD_NEVER_RUN";
    }
}
