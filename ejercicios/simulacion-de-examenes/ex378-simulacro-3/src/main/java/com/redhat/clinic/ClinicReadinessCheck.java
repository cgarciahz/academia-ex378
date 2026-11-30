package com.redhat.clinic;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

// TODO 8.2: Implement a @Readiness HealthCheck named "Clinic DB Ready"
// - Annotate call() with @Transactional (do NOT use @Blocking)
// - Include data key "criticalAdmitted" with value Patient.countCriticalAdmitted()
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@ApplicationScoped
public class ClinicReadinessCheck {

}
