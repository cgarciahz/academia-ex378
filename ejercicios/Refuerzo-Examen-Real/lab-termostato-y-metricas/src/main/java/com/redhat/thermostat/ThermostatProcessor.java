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

// TODO 1: Make this class an @ApplicationScoped CDI bean
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
public class ThermostatProcessor {

    @Inject
    MeterRegistry registry;

    // TODO 2: Wire this thermostat processor method with the correct channel names from application.properties!
    // (Use CHANNEL names, NOT Kafka topic names, to avoid 'has no downstream')
    // - Incoming channel: "temperature-readings"
    // - Outgoing channel: "thermostat-alerts"
    // - Whenever an alert is returned (COOLING_HIGH or HEATING_HIGH), increment a Counter built with:
    //   Counter.builder("thermostat.alerts.count")
    //       .description("Total thermostat alerts fired")
    //       .tags("room", reading.room, "action", action)
    //       .register(registry)
    //       .increment();
    // - Notice: returning null filters the reading and emits NOTHING!
    public ThermostatAlert evaluate(TemperatureReading reading) {
        if (reading.celsius >= 30.0) {
            // TODO 2b: increment Counter.builder(...) with action = "COOLING_HIGH"
            return new ThermostatAlert(reading.room, "COOLING_HIGH");
        } else if (reading.celsius <= 15.0) {
            // TODO 2c: increment Counter.builder(...) with action = "HEATING_HIGH"
            return new ThermostatAlert(reading.room, "HEATING_HIGH");
        }
        return null;
    }

    // TODO 3: Consume "user-events" using Message<String>:
    // - Annotate with @Incoming("user-events")
    // - Increment counter "thermostat.users.count" with 2 tags ("source", "kafka", "type", "event") using Tags.of(...)
    // - Manually acknowledge the message with return message.ack();
    public CompletionStage<Void> consumeUserEvent(Message<String> message) {
        return null;
    }
}
