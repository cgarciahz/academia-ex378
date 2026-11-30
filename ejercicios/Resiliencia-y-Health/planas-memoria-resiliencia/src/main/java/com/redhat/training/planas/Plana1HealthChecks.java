package com.redhat.training.planas;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

/**
 * ============================================================================
 * PLANA 1: SONDAS DE SALUD (@Liveness, @Readiness, implements HealthCheck)
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) Sonda de Vida (/q/health/live):
 *    @Liveness
 *    @ApplicationScoped
 *    public class MiLiveness implements HealthCheck {
 *        @Override
 *        public HealthCheckResponse call() {
 *            return HealthCheckResponse.up("Nombre de la sonda");
 *        }
 *    }
 *
 * 2) Sonda de Disponibilidad (/q/health/ready) con datos extra (.withData):
 *    @Readiness
 *    @ApplicationScoped
 *    public class MiReadiness implements HealthCheck {
 *        @Override
 *        public HealthCheckResponse call() {
 *            return HealthCheckResponse.named("Nombre")
 *                    .withData("clave", "valor")
 *                    .up()
 *                    .build();
 *        }
 *    }
 */
// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
public class Plana1HealthChecks {

    // ------------------------------------------------------------------------
    // REPETICIÓN 1: Sonda @Liveness en /q/health/live
    // - Anota la clase con @Liveness y @ApplicationScoped
    // - Haz que implemente HealthCheck
    // - Implementa public HealthCheckResponse call() devolviendo:
    //     HealthCheckResponse.up("Liveness check 1");
    // ------------------------------------------------------------------------
    @Liveness 
    @ApplicationScoped 

    public static class SondaVida1 implements  HealthCheck{

        @Override
        public HealthCheckResponse call() {
            return HealthCheckResponse.up("Liveness check 1");
        }

    }

    // ------------------------------------------------------------------------
    // REPETICIÓN 2: Sonda @Readiness simple en /q/health/ready
    // - Anota la clase con @Readiness y @ApplicationScoped
    // - Haz que implemente HealthCheck
    // - Implementa public HealthCheckResponse call() devolviendo:
    //     HealthCheckResponse.up("Readiness check 1");
    // ------------------------------------------------------------------------
    @ApplicationScoped 
    @Readiness
    public static class SondaListo1 implements HealthCheck {

        @Override
        public HealthCheckResponse call() {
            return HealthCheckResponse.up("Readiness check 1");
        }

    }

    // ------------------------------------------------------------------------
    // REPETICIÓN 3: Sonda @Readiness con .named(...).withData(...).up().build()
    // - Anota la clase con @Readiness y @ApplicationScoped
    // - Haz que implemente HealthCheck
    // - Implementa public HealthCheckResponse call() devolviendo:
    //     HealthCheckResponse.named("Database readiness")
    //             .withData("db", "H2")
    //             .up()
    //             .build();
    // ------------------------------------------------------------------------
    @Readiness
    @ApplicationScoped 

    public static class SondaConDatos implements HealthCheck {

        @Override
        public HealthCheckResponse call() {

            return HealthCheckResponse.named("Database readiness").withData("db", "H2").up().build();
        }

    }
}
