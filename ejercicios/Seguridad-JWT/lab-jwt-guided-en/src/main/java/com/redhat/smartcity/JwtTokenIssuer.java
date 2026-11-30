package com.redhat.smartcity;

import java.util.Set;

import org.eclipse.microprofile.jwt.JsonWebToken;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class JwtTokenIssuer {

    /**
     * TODO 3: Generate and sign a JWT token using io.smallrye.jwt.build.Jwt.
     * Requirements:
     *   - issuer: "https://smartcity.redhat.com"
     *   - upn: username
     *   - subject: username
     *   - audience: "smartcity-parks"
     *   - groups: Set.of(role)
     *   - custom claim "badge": badgeNumber
     *   - sign the token using .sign()
     *
     * Hint: Jwt.issuer(...).upn(...).subject(...).audience(...).groups(...).claim(...).sign();
     */

    

    public String issueToken(String username, String role, String badgeNumber) {

        String token = Jwt.issuer("https://smartcity.redhat.com")
        .upn(username)
        .subject(username)
        .audience("smartcity-parks")
        .groups(Set.of(role))
        .claim("badge", badgeNumber)
        .sign();

        return token;
    }
}
