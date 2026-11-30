package com.redhat.logistics;

import java.util.concurrent.atomic.AtomicInteger;

import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@ApplicationScoped
public class CustomsService {

    private final AtomicInteger clearedTotal = new AtomicInteger(0);

    // TODO 6.1: Inject @RestClient CustomsClient and Micrometer MeterRegistry
    @Inject 
    @RestClient 
    CustomsClient customsClient;

    @Inject 
    MeterRegistry registry;

    // TODO 6.2: Register a Gauge named "customs.cleared.gauge" after construction (@PostConstruct)
    // observing CustomsService::getClearedTotal
    @PostConstruct 
    void initMeters() {

        registry.gauge("customs.cleared.gauge", Tags.empty(),this, CustomsService::getClearedTotal);

    }

    public int getClearedTotal() {
        return clearedTotal.get();
    }

    // TODO 6.3: Annotate clearShipment with:
    // - @Retry(maxRetries = 2, delay = 100)
    // - @Timeout(500)
    // - @Fallback(fallbackMethod = "customsFallback")
    // - @WithSpan("customs-clearance-span")
    // - @Timed("customs.clearance.timer")
    // - @SpanAttribute("tracking.code") on trackingCode parameter
    @Retry(maxRetries = 2, delay = 100)
    @Timeout(500)
    @Fallback(fallbackMethod = "customsFallback")
    @WithSpan("customs-clearance-span")
    @Timed("customs.clearance.timer")    
    public Uni<String> clearShipment(@SpanAttribute("tracking.code") String trackingCode) {
        return customsClient.checkCustoms(trackingCode)
            .onItem().transform(result -> {
                clearedTotal.incrementAndGet();
                // TODO 6.4: Increment Micrometer counter "customs.cleared.count"

                registry.counter("customs.cleared.count").increment();

                return trackingCode + ":" + result;
            });
    }

    public Uni<String> customsFallback(String trackingCode) {
        return Uni.createFrom().item(trackingCode + ":MANUAL_REVIEW");
    }
}
