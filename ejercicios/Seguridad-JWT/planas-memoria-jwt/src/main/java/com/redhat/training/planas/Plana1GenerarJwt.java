package com.redhat.training.planas;

import java.util.Set;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * ============================================================================
 * PLANA 1: CREAR Y FIRMAR TOKENS JWT CON Jwt.issuer(...).sign()
 * ============================================================================
 * PLANTILLA A MEMORIZAR:
 *
 *   String token = Jwt.issuer("https://example.com/issuer")
 *           .upn("usuario@example.com")
 *           .subject("usuario@example.com")
 *           .audience("mi-app")
 *           .groups(Set.of("Admin", "User"))
 *           .claim("departamento", "IT")
 *           .sign();
 */
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class Plana1GenerarJwt {

    // TODO P1.1 (Repetición 1): Crea y firma un token JWT con:
    // - issuer: "https://example.com/issuer"
    // - upn: "admin@example.com"
    // - subject: "admin-1"
    // - audience: "parks-api"
    // - groups: Set.of("Admin")
    // - claim: ("region", "LATAM")
    // - termina con .sign()
    public String generarTokenAdmin() {

        String token = Jwt.issuer("https://example.com/issuer")
        .upn("admin@example.com")
        .subject("admin-1")
        .audience("parks-api")
        .groups(Set.of("Admin"))
        .claim("region", "LATAM")
        .sign();


        return token;
    }

    // TODO P1.2 (Repetición 2): Crea y firma un token JWT con:
    // - issuer: "https://example.com/issuer"
    // - upn: "ranger@example.com"
    // - subject: "ranger-2"
    // - audience: "parks-api"
    // - groups: Set.of("Ranger", "Subscriber")
    // - claim: ("parkCode", "P-10")
    // - termina con .sign()
    public String generarTokenRanger() {

        String token = Jwt.issuer("https://example.com/issuer")
        .upn("ranger@example.com")
        .subject("ranger-2")
        .audience("parks-api")
        .groups(Set.of("Ranger","Subscriber"))
        .claim("parkCode", "P-10")
        .sign();

        return token;
    }

    // TODO P1.3 (Repetición 3): Crea y firma un token JWT dinámico usando los parámetros:
    // - issuer: "https://example.com/issuer"
    // - upn: email
    // - subject: email
    // - audience: "parks-api"
    // - groups: Set.of(rol)
    // - claim: ("nivel", 5)
    // - termina con .sign()
    public String generarTokenPersonalizado(String email, String rol) {

        String token = Jwt.issuer("https://example.com/issuer")
        .upn(email)
        .subject(email)
        .audience("parks-api")
        .groups(Set.of(rol))
        .claim("nivel", 5)
        .sign();


        return token;
    }
}
