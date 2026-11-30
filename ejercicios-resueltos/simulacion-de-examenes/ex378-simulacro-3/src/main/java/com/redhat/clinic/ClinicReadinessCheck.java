package com.redhat.clinic;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Readiness)
// se ejecutan como una única instancia compartida al consultar /q/health/ready.
@Readiness
@ApplicationScoped
public class ClinicReadinessCheck implements HealthCheck {

    @Override
    @Transactional
    public HealthCheckResponse call() {
        return HealthCheckResponse.named("Clinic DB Ready")
                .up()
                .withData("criticalAdmitted", Patient.countCriticalAdmitted())
                .build();
    }
}
