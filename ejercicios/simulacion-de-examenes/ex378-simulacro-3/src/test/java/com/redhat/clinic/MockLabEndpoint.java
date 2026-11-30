package com.redhat.clinic;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;

@Path("/mock-lab/analyze")
@Produces(MediaType.TEXT_PLAIN)
public class MockLabEndpoint {

    private static final AtomicInteger flakyAttempts = new AtomicInteger(0);

    @GET
    @Path("/{recordCode}")
    public String analyze(
            @PathParam("recordCode") String recordCode,
            @HeaderParam("X-Clinic-Source") String clinicSource) {
        if (!"triage-service".equals(clinicSource)) {
            throw new WebApplicationException("Missing X-Clinic-Source header from CustomHeadersFactory", 400);
        }
        if ("PAT-FLAKY".equalsIgnoreCase(recordCode)) {
            if (flakyAttempts.incrementAndGet() == 1) {
                throw new WebApplicationException("Transient lab error on attempt 1", 500);
            }
            return "NORMAL";
        }
        if ("PAT-DOWN".equalsIgnoreCase(recordCode)) {
            throw new WebApplicationException("Lab analyzer offline", 500);
        }
        return "NORMAL";
    }
}
