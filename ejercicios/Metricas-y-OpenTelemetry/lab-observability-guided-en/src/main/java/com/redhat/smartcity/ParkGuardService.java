package com.redhat.smartcity;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@ApplicationScoped
public class ParkGuardService {

    private int activeAlertsCount = 0;

    // TODO 4: Inject Micrometer's MeterRegistry
    // Hint: @Inject MeterRegistry registry;
    @Inject 
    MeterRegistry registry; 

    // TODO 5: Register a Gauge named "parks.active.alerts.gauge" in @PostConstruct
    // observing ParkGuardService::getActiveAlertsCount
    // Hint:
    //   @PostConstruct
    //   void initMeters() {
    //       registry.gauge("parks.active.alerts.gauge", Tags.empty(), this, ParkGuardService::getActiveAlertsCount);
    //   }
    @PostConstruct 
    void initMeters() {
        registry.gauge("parks.active.alerts.gauge", Tags.empty(), this, ParkGuardService::getActiveAlertsCount);

    }

    public int getActiveAlertsCount() {
        return activeAlertsCount;
    }

    // TODO 6: Trace this internal CDI method with OpenTelemetry:
    //   - Annotate the method with @WithSpan("check-park-weather")
    //   - Annotate the "city" parameter with @SpanAttribute("park.city")
    //   - Inside the method, if "Madrid".equalsIgnoreCase(city), increment counter "parks.closed.count"
    //     using registry.counter("parks.closed.count").increment(); and set activeAlertsCount = 2;
    @WithSpan("check-park-weather")
    public String checkParkWeather(@SpanAttribute("park.city") String city) {
        if ("Madrid".equalsIgnoreCase(city)) {
            activeAlertsCount = 2;

            registry.counter("parks.closed.count").increment();

            return "CLOSED";
        }
        activeAlertsCount = 0;
        return "OPEN";
    }
}
