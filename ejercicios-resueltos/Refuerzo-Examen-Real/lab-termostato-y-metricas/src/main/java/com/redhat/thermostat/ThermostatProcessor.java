package com.redhat.thermostat;

import java.util.concurrent.CompletionStage;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

// MIRA: Acá se usa @ApplicationScoped porque este procesador de Reactive Messaging
// no guarda estado por petición HTTP; debe existir una única instancia compartida escuchando canales.
@ApplicationScoped
public class ThermostatProcessor {

    @Inject
    MeterRegistry registry;

    @Incoming("temperature-readings")
    @Outgoing("thermostat-alerts")
    public ThermostatAlert evaluate(TemperatureReading reading) {
        if (reading.celsius >= 30.0) {
            Counter.builder("thermostat.alerts.count")
                .description("Total thermostat alerts fired")
                .tags("room", reading.room, "action", "COOLING_HIGH")
                .register(registry)
                .increment();
            return new ThermostatAlert(reading.room, "COOLING_HIGH");
        } else if (reading.celsius <= 15.0) {
            Counter.builder("thermostat.alerts.count")
                .description("Total thermostat alerts fired")
                .tags("room", reading.room, "action", "HEATING_HIGH")
                .register(registry)
                .increment();
            return new ThermostatAlert(reading.room, "HEATING_HIGH");
        }
        return null;
    }

    @Incoming("user-events")
    public CompletionStage<Void> consumeUserEvent(Message<String> message) {
        registry.counter("thermostat.users.count", Tags.of("source", "kafka", "type", "event")).increment();
        return message.ack();
    }
}
