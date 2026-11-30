package com.redhat.logistics;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/tokens")
@Produces(MediaType.TEXT_PLAIN)
public class TokenResource {

    // TODO 4: Issue a signed JWT using io.smallrye.jwt.build.Jwt
    // - issuer: "https://logistics.redhat.com/issuer"
    // - upn: username
    // - groups: Set.of(role)
    // - claim "hub": "HUB-01"
    // - claim "permissions": Map.of("canApprove", "Supervisor".equals(role), "maxLimit", 1000)
    // - expiresIn: Duration.ofMinutes(15)
    // - sign()
    @POST
    @Path("/issue")
    public String issue(
            @QueryParam("username") @DefaultValue("carlos") String username,
            @QueryParam("role") @DefaultValue("Supervisor") String role) {

        
        String token = Jwt.issuer("https://logistics.redhat.com/issuer")
        .upn(username)
        .groups(Set.of(role))
        .claim("hub", "HUB-01")
        .claim("permissions", Map.of("canApprove", "Supervisor".equals(role), "maxLimit", 1000))
        .expiresIn(Duration.ofMinutes(15))
        .sign();

        return token;
    }
}
