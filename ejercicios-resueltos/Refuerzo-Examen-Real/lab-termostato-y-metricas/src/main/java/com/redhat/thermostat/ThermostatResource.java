package com.redhat.thermostat;

import io.micrometer.core.annotation.Counted;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

// MIRA: Acá se usa @ApplicationScoped porque este recurso REST no inyecta JsonWebToken ni @Claim
// ni guarda datos por usuario/petición; una sola instancia compartida sirve a todas las peticiones.
@Path("/thermostat")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class ThermostatResource {

    @Inject
    @Channel("audit-log")
    Emitter<String> auditEmitter;

    @GET
    @Path("/status")
    @Counted(value = "thermostat.status.count", description = "Status endpoint hits", extraTags = {"service", "thermostat", "env", "exam"})
    public String status() {
        return "THERMOSTAT_OK";
    }

    @POST
    @Path("/audit")
    public String sendAudit() {
        auditEmitter.send("MANUAL_CHECK");
        return "SENT";
    }
}
