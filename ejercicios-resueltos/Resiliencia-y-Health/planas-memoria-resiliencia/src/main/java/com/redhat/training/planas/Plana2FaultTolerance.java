package com.redhat.training.planas;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.InternalServerErrorException;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;

/**
 * ============================================================================
 * PLANA 2: LOS 4 ESCUDOS DE FAULT TOLERANCE (@Timeout, @Retry, @Fallback, @CircuitBreaker)
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) @Timeout(1000) -> Si tarda más de 1000 ms, corta y lanza TimeoutException
 *
 * 2) @Retry(maxRetries = 3, delay = 100, retryOn = InternalServerErrorException.class)
 *
 * 3) @Fallback(fallbackMethod = "miPlanB")
 *    ¡REGLA SAGRADA!: El método "miPlanB" DEBE tener EXACTAMENTE el mismo
 *    tipo de retorno y los mismos parámetros que el método original.
 *
 * 4) @CircuitBreaker(requestVolumeThreshold = 2, failureRatio = 1.0, delay = 30000)
 *    - requestVolumeThreshold: cuántas peticiones mira en la ventana
 *    - failureRatio: de 0.0 a 1.0 (ej. 0.5 = 50%, 1.0 = 100%)
 *    - delay: milisegundos que el circuito se queda abierto rechazando llamadas al instante
 */
// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@ApplicationScoped
public class Plana2FaultTolerance {

    public int intentos1 = 0;
    public int intentos2 = 0;

    // ========================================================================
    // BLOQUE A: 2 Repeticiones de @Timeout
    // ========================================================================

    // TODO P2.1: Anota este método con @Timeout(200) para que falle si tarda más de 200 ms
    @Timeout(200)
    public String operacionLenta1() throws InterruptedException {
        Thread.sleep(600);
        return "NUNCA_LLEGA";
    }

    // TODO P2.2: Anota este método con @Timeout(150) y además ponle @Fallback(fallbackMethod = "respaldoLento2")
    @Timeout(150)
    @Fallback(fallbackMethod = "respaldoLento2")
    public String operacionLenta2(String usuario) throws InterruptedException {
        Thread.sleep(500);
        return "NUNCA_LLEGA";
    }

    // TODO P2.3: Escribe el método "respaldoLento2" con la MISMA firma que operacionLenta2(String usuario)
    // y haz que retorne: "RESPALDO_TIMEOUT:" + usuario
    public String respaldoLento2(String usuario) throws InterruptedException {    
        return "RESPALDO_TIMEOUT:" + usuario;
    }

    // ========================================================================
    // BLOQUE B: 2 Repeticiones de @Retry(maxRetries, delay, retryOn)
    // ========================================================================

    // TODO P2.4: Anota con @Retry(maxRetries = 3, delay = 10, retryOn = InternalServerErrorException.class)
    @Retry(maxRetries = 3, delay=10, retryOn=InternalServerErrorException.class)
    public String reintentarOperacion1() {
        intentos1++;
        if (intentos1 < 3) {
            throw new InternalServerErrorException("Fallo temporal");
        }
        return "EXITO_TRAS_REINTENTAR_1";
    }

    // TODO P2.5: Anota con @Retry(maxRetries = 4, delay = 10, retryOn = IllegalStateException.class)
    @Retry(maxRetries = 4, delay = 10, retryOn = IllegalStateException.class)
    public String reintentarOperacion2() {
        intentos2++;
        if (intentos2 < 4) {
            throw new IllegalStateException("Fallo temporal");
        }
        return "EXITO_TRAS_REINTENTAR_2";
    }

    // ========================================================================
    // BLOQUE C: 2 Repeticiones de @Fallback(fallbackMethod = "...")
    // ========================================================================

    // TODO P2.6: Anota con @Fallback(fallbackMethod = "precioPorDefecto")
    @Fallback(fallbackMethod = "precioPorDefecto")
    public int consultarPrecio(String codigoProducto) {
        throw new RuntimeException("Servicio de precios caído");
    }

    // TODO P2.7: Crea el método "precioPorDefecto" con la MISMA firma (public int precioPorDefecto(String codigoProducto))
    // que retorne 99.
    public int precioPorDefecto(String codigoProducto) {
        return 99;
    }

    // ========================================================================
    // BLOQUE D: Repetición de @CircuitBreaker(requestVolumeThreshold, failureRatio, delay)
    // ========================================================================

    // TODO P2.8: Anota este método con:
    //   @CircuitBreaker(requestVolumeThreshold = 2, failureRatio = 1.0, delay = 10000)
    //   @Fallback(fallbackMethod = "circuitoAbiertoFallback")

    @CircuitBreaker(requestVolumeThreshold = 2, failureRatio =  1.0, delay = 10000)
    @Fallback(fallbackMethod = "circuitoAbiertoFallback")
    public String llamadaProtegidaPorCircuito(boolean fallar) {
        if (fallar) {
            throw new InternalServerErrorException("Fallo en servidor remoto");
        }
        return "RESPUESTA_NORMAL";
    }

    // TODO P2.9: Crea el método "circuitoAbiertoFallback(boolean fallar)" que retorne "CIRCUITO_EN_RESPALDO"
    public String circuitoAbiertoFallback(boolean fallar) {        
        return "CIRCUITO_EN_RESPALDO";
    }


}
