package com.redhat.logistics;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;

// TODO 9.1: Implement a @Liveness HealthCheck returning HealthCheckResponse.up("Logistics Service Alive")

// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@Liveness 
@ApplicationScoped
public class LogisticsLivenessCheck implements HealthCheck{

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Logistics Service Alive");
    }

}
