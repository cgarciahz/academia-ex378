package com.redhat.logistics;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

// TODO 9.2: Implement a @Readiness HealthCheck named "Logistics DB Ready"
// - Annotate call() with @Transactional (do NOT use @Blocking)
// - Include data key "pendingUrgent" with value Shipment.countUrgentPending()
//   Hint: HealthCheckResponse.named("Logistics DB Ready").up().withData("pendingUrgent", ...).build()
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@ApplicationScoped
@Readiness
public class LogisticsReadinessCheck implements HealthCheck{

    @Override
    @Transactional 
    public HealthCheckResponse call() {

        return HealthCheckResponse.named("Logistics DB Ready")
                .up()
                .withData("pendingUrgent", Shipment.countUrgentPending())
                .build();

       
    }

}
