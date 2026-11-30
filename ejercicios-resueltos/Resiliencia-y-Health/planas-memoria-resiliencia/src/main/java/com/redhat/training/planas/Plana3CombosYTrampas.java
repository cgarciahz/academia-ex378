package com.redhat.training.planas;

import java.time.temporal.ChronoUnit;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.faulttolerance.Bulkhead;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;

/**
 * ============================================================================
 * PLANA 3: COMBOS REALES Y TRAMPAS DE FAULT TOLERANCE (Memoria Muscular)
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) @Retry con abortOn (¡No reintentes si el cliente pidió algo que NO existe!):
 *    @Retry(maxRetries = 3, delay = 10, retryOn = InternalServerErrorException.class, abortOn = NotFoundException.class)
 *
 * 2) @Fallback con skipOn (¡Deja pasar el 404 NotFoundException sin activar el Plan B!):
 *    @Fallback(fallbackMethod = "miPlanB", skipOn = NotFoundException.class)
 *
 * 3) @CircuitBreaker completo con los 4 atributos clave:
 *    @CircuitBreaker(
 *        requestVolumeThreshold = 4,
 *        failureRatio = 0.5,
 *        delay = 5000,
 *        successThreshold = 2
 *    )
 *
 * 4) @Timeout con ChronoUnit:
 *    @Timeout(value = 200, unit = ChronoUnit.MILLIS)
 *
 * 5) @Bulkhead(2) -> Máximo 2 ejecuciones simultáneas (concurrentes).
 */
// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@ApplicationScoped
public class Plana3CombosYTrampas {

    private int intentosAbort = 0;
    private int intentosCombo = 0;

    public void resetContadores() {
        intentosAbort = 0;
        intentosCombo = 0;
    }

    public int getIntentosAbort() {
        return intentosAbort;
    }

    public int getIntentosCombo() {
        return intentosCombo;
    }

    // ========================================================================
    // BLOQUE A: @Retry con abortOn (NO reintentar ante NotFoundException)
    // ========================================================================

    // TODO P3.1: Anota este método con:
    //   @Retry(maxRetries = 3, delay = 10, abortOn = NotFoundException.class)
    @Retry(maxRetries = 3, delay = 10,  abortOn =  NotFoundException.class)
    public String buscarSinReintentarSiNoExiste(boolean lanzar404) {
        intentosAbort++;
        if (lanzar404) {
            throw new NotFoundException("No existe, no reintentes");
        }
        return "ENCONTRADO";
    }

    // ========================================================================
    // BLOQUE B: @Fallback con skipOn (dejar pasar NotFoundException)
    // ========================================================================

    // TODO P3.2: Anota este método con:
    //   @Fallback(fallbackMethod = "respaldoSeguro", skipOn = NotFoundException.class)
    @Fallback(fallbackMethod =  "respaldoSeguro", skipOn = NotFoundException.class)
    public String obtenerConSkipOn(String modo) {
        if ("404".equals(modo)) {
            throw new NotFoundException("404 real");
        }
        if ("500".equals(modo)) {
            throw new InternalServerErrorException("Fallo remoto");
        }
        return "OK";
    }

    // TODO P3.3: Escribe el método "respaldoSeguro(String modo)" con la MISMA firma
    // y haz que retorne: "RESPALDO_POR_ERROR:" + modo
    public String respaldoSeguro(String modo) {
        
        return "RESPALDO_POR_ERROR:"+ modo;
    }

    // ========================================================================
    // BLOQUE C: Combo @Timeout + @Retry + @Fallback
    // ========================================================================

    // TODO P3.4: Anota este método con las 3 anotaciones juntas:
    //   @Timeout(value = 100, unit = ChronoUnit.MILLIS)
    //   @Retry(maxRetries = 2, delay = 10)
    //   @Fallback(fallbackMethod = "respaldoCombo")
    @Timeout(value = 100, unit = ChronoUnit.MILLIS)
    @Retry(maxRetries = 2, delay = 10)
    @Fallback(fallbackMethod = "respaldoCombo")
    public String llamadaComboLenta() throws InterruptedException {
        intentosCombo++;
        Thread.sleep(300);
        return "NUNCA_LLEGA";
    }

    // TODO P3.5: Escribe el método "respaldoCombo()" con la MISMA firma:
    //   public String respaldoCombo() throws InterruptedException
    // y haz que retorne: "COMBO_RESCATADO"
    public String respaldoCombo() throws InterruptedException {       
        return "COMBO_RESCATADO";
    }

    // ========================================================================
    // BLOQUE D: @CircuitBreaker completo con successThreshold = 2
    // ========================================================================

    // TODO P3.6: Anota este método con:
    //   @CircuitBreaker(requestVolumeThreshold = 2, failureRatio = 1.0, delay = 300, successThreshold = 2)
    //   @Fallback(fallbackMethod = "respaldoCircuitoRecuperable")
    @CircuitBreaker(requestVolumeThreshold = 2, failureRatio = 1.0, delay = 300, successThreshold = 2)
    @Fallback(fallbackMethod = "respaldoCircuitoRecuperable")
    public String servicioConRecuperacion(boolean fallar) {
        if (fallar) {
            throw new InternalServerErrorException("Servicio caído");
        }
        return "SERVICIO_SANO";
    }

    // TODO P3.7: Escribe el método "respaldoCircuitoRecuperable(boolean fallar)" que retorne "CIRCUITO_ABIERTO"
    public String respaldoCircuitoRecuperable(boolean fallar) {       
        return "CIRCUITO_ABIERTO";
    }

    // ========================================================================
    // BLOQUE E: @Bulkhead (Límite de concurrencia)
    // ========================================================================

    // TODO P3.8: Anota este método con @Bulkhead(1) para permitir máximo 1 llamada simultánea
    @Bulkhead(1)
    public String tareaPesadaUnica() throws InterruptedException {
        Thread.sleep(150);
        return "COMPLETADO";
    }
}
