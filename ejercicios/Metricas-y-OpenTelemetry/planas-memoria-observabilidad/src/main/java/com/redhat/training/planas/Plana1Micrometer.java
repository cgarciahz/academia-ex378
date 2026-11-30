package com.redhat.training.planas;

import java.util.function.Supplier;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * ============================================================================
 * PLANA 1: MICROMETER METRICS (MeterRegistry, counter, timer, gauge, @Counted, @Timed)
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) Inyectar MeterRegistry:
 *    @Inject
 *    MeterRegistry registry;
 *
 * 2) Counter (Odómetro que solo sube):
 *    registry.counter("mi.contador.count").increment();
 *
 * 3) Timer programático (Cronómetro):
 *    return registry.timer("mi.timer")
 *            .wrap((Supplier<String>) () -> hacerTrabajo())
 *            .get();
 *    // (o si es void: registry.timer("mi.timer").record(() -> hacerTrabajoVoid());)
 *
 * 4) Gauge (Termómetro de valor actual, se registra UNA vez en @PostConstruct):
 *    @PostConstruct
 *    void init() {
 *        registry.gauge("mi.gauge", Tags.empty(), this, MiClase::getValorActual);
 *    }
 *
 * 5) Anotaciones declarativas sobre métodos:
 *    @Counted(value = "mi.metodo.count")
 *    @Timed(value = "mi.metodo.timer")
 */
// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@Path("/plana-metrics")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class Plana1Micrometer {

    private int temperaturaActual = 25;

    // TODO P1.1: Inyecta MeterRegistry usando @Inject
    @Inject 
    MeterRegistry registry;

    // TODO P1.2: Anota este método con @PostConstruct y registra el Gauge:
    //   registry.gauge("plana.temperatura.gauge", Tags.empty(), this, Plana1Micrometer::getTemperaturaActual);
    @PostConstruct 
    void initMeters() {

        registry.gauge("plana.temperatura.gauge", Tags.empty(), this, Plana1Micrometer::getTemperaturaActual);

    }

    public int getTemperaturaActual() {
        return temperaturaActual;
    }

    public void setTemperaturaActual(int temp) {
        this.temperaturaActual = temp;
    }

    // TODO P1.3 (Repetición 1 de Counter): Incrementa el contador "plana.visitas.count" con registry.counter(...).increment()
    @GET
    @Path("/visita")
    public String registrarVisita() {

        registry.counter("plana.visitas.count").increment();

        return "VISITA_OK";
    }

    // TODO P1.4 (Repetición 2 de Counter): Incrementa el contador "plana.alertas.count" con registry.counter(...).increment()
    @GET
    @Path("/alerta")
    public String registrarAlerta() {

        registry.counter("plana.alertas.count").increment();

        return "ALERTA_OK";
    }

    // TODO P1.5 (Timer programático): Envuelve la llamada a calcularLento() con:
    //   return registry.timer("plana.calculo.timer")
    //           .wrap((Supplier<String>) () -> calcularLento())
    //           .get();
    @GET
    @Path("/calculo")
    public String medirCalculo() {

        String solucion =  registry.timer("plana.calculo.timer").wrap((Supplier<String>) () -> calcularLento()).get();

        return solucion;
    }

    private String calcularLento() {
        return "CALCULO_OK";
    }

    // TODO P1.6 (Métricas declarativas con anotaciones):
    // Anota este método con:
    //   @Counted(value = "plana.declarativo.count")
    //   @Timed(value = "plana.declarativo.timer")
    @GET
    @Path("/declarativo")
    @Counted(value = "plana.declarativo.count")
    @Timed(value = "plana.declarativo.timer")
    public String endpointDeclarativo() {
        return "DECLARATIVO_OK";
    }
}
