package com.redhat.clinic;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

// MIRA: Acá se usa @ApplicationScoped porque este recurso solo genera JWTs sin estado por petición
// (no inyecta JsonWebToken ni @Claim del usuario entrante).
@ApplicationScoped
@Path("/auth")
@Produces(MediaType.TEXT_PLAIN)
public class ClinicAuthResource {

    @POST
    @Path("/login")
    public String login(
            @QueryParam("username") @DefaultValue("dr.carlos") String username,
            @QueryParam("role") @DefaultValue("Doctor") String role) {
        return Jwt.issuer("https://clinic.redhat.com/issuer")
                .upn(username)
                .groups(Set.of(role))
                .claim("shift", "NIGHT")
                .claim("badge", Map.of("level", "Doctor".equals(role) ? 5 : 2, "wing", "North"))
                .expiresIn(Duration.ofMinutes(15))
                .sign();
    }
}
