package com.redhat.training.conference.session;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ApplicationPath;

// TODO 2: Register this class as an application-scoped Readiness health check probe
// returning UP with the message "Service is ready"
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@ApplicationScoped 
@Readiness 
public class ReadinessCheck implements HealthCheck{

    @Override
    public HealthCheckResponse call() {
       return HealthCheckResponse.up("Service is ready");
    }

}
