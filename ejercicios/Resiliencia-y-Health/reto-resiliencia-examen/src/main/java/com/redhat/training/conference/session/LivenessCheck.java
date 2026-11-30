package com.redhat.training.conference.session;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;

import jakarta.enterprise.context.ApplicationScoped;

// TODO 1: Register this class as an application-scoped Liveness health check probe
// returning UP with the message "Service is alive"
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@Liveness 
@ApplicationScoped 
public class LivenessCheck implements HealthCheck{

    @Override
    public HealthCheckResponse call() {
       return HealthCheckResponse.up("Service is alive");
    }

}
