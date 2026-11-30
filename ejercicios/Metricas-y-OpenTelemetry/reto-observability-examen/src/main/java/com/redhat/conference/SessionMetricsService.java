package com.redhat.conference;

import io.micrometer.core.annotation.Counted;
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
public class SessionMetricsService {

    private int activeRegistrations = 0;

    // TODO 4: Inject Micrometer's MeterRegistry
    @Inject 
    MeterRegistry registry;

    // TODO 5: Register a Gauge named "conference.registrations.gauge" after bean construction
    // observing SessionMetricsService::getActiveRegistrations
    @PostConstruct 
    void initMeters() {

        registry.gauge("conference.registrations.gauge", Tags.empty(),this, SessionMetricsService::getActiveRegistrations);

    }

    public int getActiveRegistrations() {
        return activeRegistrations;
    }

    // TODO 6: Create a custom OpenTelemetry Span named "register-attendee-span" on this method,
    // capture the "sessionCode" parameter as Span attribute "session.code",
    // and increment a Micrometer counter named "conference.registrations.count"

    @WithSpan("register-attendee-span")
    @Counted("conference.registrations.count")
    public String registerAttendee(@SpanAttribute("session.code") String sessionCode) {
        activeRegistrations++;
        return "REGISTERED:" + sessionCode;
    }
}
