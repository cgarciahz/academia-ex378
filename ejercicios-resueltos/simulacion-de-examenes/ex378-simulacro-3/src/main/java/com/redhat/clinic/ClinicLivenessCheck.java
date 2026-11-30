package com.redhat.clinic;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;

// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks de MicroProfile
// son consultados periódicamente por Kubernetes (/q/health/live) sin estado por usuario.
@Liveness
@ApplicationScoped
public class ClinicLivenessCheck implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Clinic Service Alive");
    }
}
