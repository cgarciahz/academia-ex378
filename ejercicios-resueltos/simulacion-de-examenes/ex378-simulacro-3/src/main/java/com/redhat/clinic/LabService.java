package com.redhat.clinic;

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
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// MIRA: Acá se usa @ApplicationScoped porque este servicio mantiene estado compartido global
// (processedSamples + Gauge registrado una sola vez en @PostConstruct + @CircuitBreaker).
@ApplicationScoped
public class LabService {

    private final AtomicInteger processedSamples = new AtomicInteger(0);

    @Inject
    @RestClient
    LabClient labClient;

    @Inject
    MeterRegistry registry;

    @PostConstruct
    void initMeters() {
        registry.gauge("lab.samples.gauge", Tags.empty(), this, LabService::getProcessedSamples);
    }

    public int getProcessedSamples() {
        return processedSamples.get();
    }

    @Retry(maxRetries = 2, delay = 100)
    @Timeout(500)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 2000)
    @Fallback(fallbackMethod = "labFallback")
    @WithSpan("lab-analysis-span")
    @Timed("lab.analysis.timer")
    public Uni<String> runAnalysis(@SpanAttribute("record.code") String recordCode) {
        return labClient.analyzeSample(recordCode)
            .onItem().transform(result -> {
                processedSamples.incrementAndGet();
                registry.counter("lab.samples.count").increment();
                return recordCode + ":" + result;
            });
    }

    public Uni<String> labFallback(String recordCode) {
        return Uni.createFrom().item(recordCode + ":LAB_DEFERRED");
    }
}
