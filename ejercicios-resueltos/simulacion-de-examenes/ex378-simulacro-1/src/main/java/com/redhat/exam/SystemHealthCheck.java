package com.redhat.exam;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

// TODO 7: Implement a @Readiness HealthCheck named "Exam DB Ready"
// (Do NOT put @Blocking on call(); HealthCheck already runs on a worker thread)
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@ApplicationScoped
@Readiness
public class SystemHealthCheck implements  HealthCheck{

    @Override
    public HealthCheckResponse call() {
       return HealthCheckResponse.up("Exam DB Ready");
    }

}
