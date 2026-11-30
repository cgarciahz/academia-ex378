package com.redhat.smartcity;

import java.util.List;

import com.redhat.smartcity.weather.WeatherWarning;
import com.redhat.smartcity.weather.WeatherWarningLevel;
import com.redhat.smartcity.weather.WeatherWarningType;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;

@Path("/mock-weather/warnings")
@Produces(MediaType.APPLICATION_JSON)
public class MockWeatherResource {

    @GET
    @Path("/{city}")
    public List<WeatherWarning> getWarnings(@PathParam("city") String city) {
        if ("Amsterdam".equalsIgnoreCase(city)) {
            WeatherWarning warning = new WeatherWarning();
            warning.city = "Amsterdam";
            warning.level = WeatherWarningLevel.Red;
            warning.type = WeatherWarningType.Storm;
            return List.of(warning);
        }
        if ("Brussels".equalsIgnoreCase(city)) {
            throw new WebApplicationException("Simulated weather service outage", 500);
        }
        return List.of();
    }
}
