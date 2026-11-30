package com.redhat.logistics;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;

@Path("/mock-customs/clear")
@Produces(MediaType.TEXT_PLAIN)
public class MockCustomsEndpoint {

    private static final AtomicInteger flakyAttempts = new AtomicInteger(0);

    @GET
    @Path("/{trackingCode}")
    public String clear(@PathParam("trackingCode") String trackingCode) {
        if ("TRK-FLAKY".equalsIgnoreCase(trackingCode)) {
            if (flakyAttempts.incrementAndGet() == 1) {
                throw new WebApplicationException("Transient failure on attempt 1", 500);
            }
            return "CLEARED";
        }
        if ("TRK-DOWN".equalsIgnoreCase(trackingCode)) {
            throw new WebApplicationException("Customs service unavailable", 500);
        }
        return "CLEARED";
    }
}
