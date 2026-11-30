package com.redhat.training.planas;

import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * ============================================================================
 * PLANA 2: PROTEGER ENDPOINTS (@RolesAllowed, @PermitAll, @DenyAll, @Inject JsonWebToken)
 * ============================================================================
 * REGLA SAGRADA DEL GUARDIA DE SEGURIDAD:
 *   - @PermitAll           -> Entra cualquiera (¡ni siquiera necesita token!)
 *   - @RolesAllowed("...") -> Necesita token válido + tener ese rol en "groups"
 *   - @DenyAll             -> Prohibido para TODOS (siempre devuelve 403/401)
 *   - @Inject JsonWebToken -> Lee los datos de la pulsera VIP (jwt.getName(), jwt.getClaim("..."))
 */
// MIRA: Acá se usa @RequestScoped porque esta clase maneja contexto/identidad por petición HTTP
// (por ejemplo JsonWebToken, @Claim o SecurityContext); cada request recibe su propia instancia.
@Path("/plana-seguridad")
@RequestScoped
@Produces(MediaType.TEXT_PLAIN)
public class Plana2SeguridadEndpoints {

    // TODO P2.1: Inyecta el JsonWebToken usando @Inject
    @Inject
    JsonWebToken jwt;

    // TODO P2.2: Anota este método con @PermitAll para que sea público sin token
    @GET
    @Path("/publico")
    @PermitAll 
    public String endpointPublico() {
        return "PUBLICO_OK";
    }

    // TODO P2.3: Anota este método con @RolesAllowed("Admin")
    // y devuelve "ADMIN:" + jwt.getName()
    @RolesAllowed("Admin")
    @GET
    @Path("/solo-admin")
    public String endpointSoloAdmin() {
        return "ADMIN:" + jwt.getName();
    }

    // TODO P2.4: Anota este método con @RolesAllowed({ "Admin", "Ranger" })
    // y devuelve "STAFF:" + jwt.getName() + ":" + jwt.getClaim("parkCode")
    @RolesAllowed({"Admin", "Ranger"})
    @GET
    @Path("/staff")
    public String endpointStaff() {
        return "STAFF:" + jwt.getName() + ":" + jwt.getClaim("parkCode");
    }

    // TODO P2.5: Anota este método con @DenyAll para bloquearlo a todo el mundo
    @GET
    @Path("/bloqueado")
    @DenyAll 
    public String endpointBloqueado() {
        return "NUNCA_DEBE_ENTRAR";
    }
}
