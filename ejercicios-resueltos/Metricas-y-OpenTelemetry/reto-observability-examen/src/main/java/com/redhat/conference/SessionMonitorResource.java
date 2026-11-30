package com.redhat.conference;

import java.util.function.Supplier;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/conference")
@Produces(MediaType.TEXT_PLAIN)
public class SessionMonitorResource {

    @Inject
    SessionMetricsService metricsService;

    @Inject
    MeterRegistry registry;

    // TODO 7: Add declarative Micrometer annotations to count calls as "conference.catalog.count"
    // and time execution as "conference.catalog.timer"
    @GET
    @Path("/catalog")
    @Counted("conference.catalog.count")
    @Timed("conference.catalog.timer")
    public String getCatalog() {
        return "EX378-TRACK";
    }

    // TODO 8: Wrap metricsService.registerAttendee(code) in a programmatic Micrometer Timer
    // named "conference.register.timer" and return its result
    @POST
    @Path("/register/{code}")
    public String register(@PathParam("code") String code) {

        String respuesta = registry.timer("conference.register.timer").wrap((Supplier<String>) () -> metricsService.registerAttendee(code)).get();


        return respuesta ;
    }
}


