package com.redhat.smartcity;

import java.util.Arrays;
import java.util.List;

import com.redhat.smartcity.weather.WeatherService;
import com.redhat.smartcity.weather.WeatherWarning;
import com.redhat.smartcity.weather.WeatherWarningLevel;
import com.redhat.smartcity.weather.WeatherWarningType;
import io.micrometer.core.instrument.MeterRegistry;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.logging.Log;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@ApplicationScoped
public class ParkGuard {

    // TODO 4.1: Inject the WeatherService REST Client using @Inject and @RestClient
    @Inject 
    @RestClient
    WeatherService weatherService;

    // TODO 4.2: Inject Micrometer's MeterRegistry
    @Inject 
    MeterRegistry registry;

    private final List<WeatherWarningLevel> unsafeLevels = Arrays.asList(
        WeatherWarningLevel.Orange,
        WeatherWarningLevel.Red
    );

    private final List<WeatherWarningType> unsafeTypes = Arrays.asList(
        WeatherWarningType.Storm,
        WeatherWarningType.Rain,
        WeatherWarningType.Snow,
        WeatherWarningType.Wind
    );

    // TODO 4.3: Add Fault Tolerance and OpenTelemetry annotations to checkWeatherForPark:
    // - @Timeout (500ms or default)
    // - @Fallback(fallbackMethod = "assumeNoWarnings")
    // - @WithSpan("check-weather-span")

    @Timeout(500)
    @Fallback(fallbackMethod = "assumeNoWarnings")
    @WithSpan("check-weather-span")
    public Uni<Void> checkWeatherForPark(Park park) {
        return weatherService.getWarningsByCity(park.city)
            .emitOn(Infrastructure.getDefaultWorkerPool())
            .onItem().invoke(warnings -> {
                for (WeatherWarning warning : warnings) {
                    if (updateParkBasedOnWarning(park, warning)) {
                        return;
                    }
                }
            })
            .replaceWithVoid();
    }

    public Uni<Void> assumeNoWarnings(Park park) {
        Log.warn("Weather service is not reachable. Assuming no warnings for park " + park.id + " (" + park.name + ").");
        return Uni.createFrom().voidItem();
    }

    @Transactional
    public boolean updateParkBasedOnWarning(Park park, WeatherWarning warning) {
        Park managedPark = Park.findById(park.id);
        if (managedPark == null) {
            return false;
        }
        if (mustCloseParkDueTo(warning)) {
            closePark(managedPark);
            // TODO 4.4: Increment a Micrometer counter named "parksAffected.count"
            // Hint: registry.counter("...").increment();
            registry.counter("parksAffected.count").increment();
            return true;
        }
        openPark(managedPark);
        return false;
    }

    private boolean mustCloseParkDueTo(WeatherWarning warning) {
        return unsafeLevels.contains(warning.level) && unsafeTypes.contains(warning.type);
    }

    private void closePark(Park park) {
        park.status = Park.Status.CLOSED;
        park.persist();
    }

    private void openPark(Park park) {
        park.status = Park.Status.OPEN;
        park.persist();
    }
}
