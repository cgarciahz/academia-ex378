package com.redhat.clinic;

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
public class ClinicAuthResource {

    // TODO 3: Issue a signed JWT using io.smallrye.jwt.build.Jwt
    // - issuer: "https://clinic.redhat.com/issuer"
    // - upn: username
    // - groups: Set.of(role)
    // - claim "shift": "NIGHT"
    // - claim "badge": Map.of("level", "Doctor".equals(role) ? 5 : 2, "wing", "North")
    // - expiresIn: Duration.ofMinutes(15)
    // - sign()
    @POST
    @Path("/login")
    public String login(
            @QueryParam("username") @DefaultValue("dr.carlos") String username,
            @QueryParam("role") @DefaultValue("Doctor") String role) {


                String token = Jwt.issuer("https://clinic.redhat.com/issuer")
                .upn(username)
                .groups(Set.of(role))
                .claim("shift", "NIGHT")
                .claim("badge", Map.of("level", "Doctor".equals(role)?5:2,"wing","North"))
                .expiresIn(Duration.ofMinutes(15))
                .sign();


        return token;
    }
}
