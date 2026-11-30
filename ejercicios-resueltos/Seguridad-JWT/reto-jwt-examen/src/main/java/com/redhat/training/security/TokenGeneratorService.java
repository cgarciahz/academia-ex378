package com.redhat.training.security;

import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

// TODO 2: Implement createToken(String email, String role, String department)
// to generate and sign a JWT token with:
//   - issuer: "https://redhat.com/ex378"
//   - upn: email
//   - subject: email
//   - audience: "conference-api"
//   - groups: role
//   - custom claim "department": department
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class TokenGeneratorService {

    public String createToken(String email, String role, String department) {

        String token = Jwt.issuer("https://redhat.com/ex378")
        .upn(email)
        .subject(email)
        .audience("conference-api")
        .groups(Set.of(role))
        .claim("department", department)
        .sign();

        return token;
    }
}
