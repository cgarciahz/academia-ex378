package com.redhat.exam;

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
@Path("/auth")
@Produces(MediaType.TEXT_PLAIN)
public class AuthResource {

    // TODO 3: Implement JWT token generation using io.smallrye.jwt.build.Jwt
    // - issuer: "https://exam.redhat.com/issuer"
    // - upn: username
    // - groups: Set.of(role)
    // - claim "department": "Operations"
    // - claim "profile": Map.of("zone", "North", "clearance", 3)
    // - expiresIn: Duration.ofMinutes(15)
    // - sign()
    @POST
    @Path("/token")
    public String issueToken(
            @QueryParam("username") @DefaultValue("carlos") String username,
            @QueryParam("role") @DefaultValue("Admin") String role) {

                String token = Jwt.issuer("https://exam.redhat.com/issuer")
                                .upn(username)
                                .groups(Set.of(role))
                                .claim("department", "Operations")
                                .claim("profile", Map.of("zone","North","clearance",3))
                                .expiresIn(Duration.ofMinutes(15))
                                .sign();

        return token;
    }
}
