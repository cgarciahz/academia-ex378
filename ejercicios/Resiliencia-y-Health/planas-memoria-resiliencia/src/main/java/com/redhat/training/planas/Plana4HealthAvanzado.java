package com.redhat.training.planas;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ApplicationPath;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;
import org.eclipse.microprofile.health.Startup;

/**
 * ============================================================================
 * PLANA 4: @Startup, .status(boolean) DINÁMICO Y SONDA COMBINADA
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) Sonda de Arranque (/q/health/started):
 *    @Startup
 *    @ApplicationScoped
 *    public class MiStartup implements HealthCheck { ... }
 *
 * 2) Sonda condicional con .status(boolean):
 *    return HealthCheckResponse.named("Nombre")
 *            .withData("clave", "valor")
 *            .status(todoBien) // true = UP (200), false = DOWN (503)
 *            .build();
 *
 * 3) Sonda combinada (@Liveness y @Readiness en la misma clase):
 *    @Liveness
 *    @Readiness
 *    @ApplicationScoped
 *    public class SondaDoble implements HealthCheck { ... }
 */
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
public class Plana4HealthAvanzado {

    public static boolean cacheLista = true;

    // ------------------------------------------------------------------------
    // TODO P4.1: Sonda @Startup en /q/health/started
    // - Anota con @Startup y @ApplicationScoped
    // - Haz que implemente HealthCheck
    // - Devuelve HealthCheckResponse.up("Startup warmup complete");
    // ------------------------------------------------------------------------
    @ApplicationScoped 
    @Startup
    public static class SondaArranque implements HealthCheck{

        @Override
        public HealthCheckResponse call() {
            return HealthCheckResponse.up("Startup warmup complete");
        }

    }

    // ------------------------------------------------------------------------
    // TODO P4.2: Sonda @Readiness dinámica usando .named(...).withData(...).status(cacheLista).build()
    // - Anota con @Readiness y @ApplicationScoped
    // - Haz que implemente HealthCheck
    // - Devuelve:
    //     HealthCheckResponse.named("Cache readiness")
    //             .withData("cache", "in-memory")
    //             .status(cacheLista)
    //             .build();
    // ------------------------------------------------------------------------
    @ApplicationScoped 
    @Readiness
    public static class SondaDinamica implements  HealthCheck{

        @Override
        public HealthCheckResponse call() {
           return HealthCheckResponse.named("Cache readiness").withData("cache","in-memory").status(cacheLista).build();
        }

    }

    // ------------------------------------------------------------------------
    // TODO P4.3: Sonda combinada (@Liveness y @Readiness juntos)
    // - Anota con @Liveness, @Readiness y @ApplicationScoped
    // - Haz que implemente HealthCheck
    // - Devuelve HealthCheckResponse.up("Combined health check");
    // ------------------------------------------------------------------------
    @ApplicationScoped  
    @Liveness 
    @Readiness 
    public static class SondaCombinada implements  HealthCheck{

        @Override
        public HealthCheckResponse call() {
            return HealthCheckResponse.up("Combined health check");
        }

    }
}
