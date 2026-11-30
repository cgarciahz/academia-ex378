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

// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@Path("/thermostat")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class ThermostatResource {

    // TODO 4: Inject Emitter<String> for outgoing channel "audit-log"
    Emitter<String> auditEmitter;

    // TODO 5: Annotate status() with @Counted:
    // - value = "thermostat.status.count"
    // - description = "Status endpoint hits"
    // - extraTags = {"service", "thermostat", "env", "exam"}
    @GET
    @Path("/status")
    public String status() {
        return "THERMOSTAT_OK";
    }

    @POST
    @Path("/audit")
    public String sendAudit() {
        // TODO 6: Send "MANUAL_CHECK" via auditEmitter
        return "SENT";
    }
}
