package com.redhat.exam;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;

@Path("/mock-weather/status")
@Produces(MediaType.TEXT_PLAIN)
public class MockWeatherEndpoint {

    @GET
    @Path("/{city}")
    public String getStatus(@PathParam("city") String city) {
        if ("Madrid".equalsIgnoreCase(city)) {
            throw new WebApplicationException("Simulated outage", 500);
        }
        return "SUNNY";
    }
}
