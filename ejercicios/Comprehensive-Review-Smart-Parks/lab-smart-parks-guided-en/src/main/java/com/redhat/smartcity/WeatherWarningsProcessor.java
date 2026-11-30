package com.redhat.smartcity;

import java.util.List;
import java.util.concurrent.CompletionStage;

import com.redhat.smartcity.weather.WeatherWarning;
import io.quarkus.logging.Log;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;

// TODO 6.1: Mark this bean as @ApplicationScoped
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped 
public class WeatherWarningsProcessor {

    @Inject
    ParkGuard guard;

    // TODO 6.2: Inject an Emitter<List<Park>> for outgoing channel "parks-under-warning"
    @Inject 
    @Channel("parks-under-warning")
    Emitter<List<Park>> emitter;

    // TODO 6.3: Consume messages from incoming channel "weather-warnings" inside a transaction (@Transactional)
    @Incoming("weather-warnings")
    @Transactional 
    @Blocking
    public CompletionStage<Void> processWeatherWarning(WeatherWarning warning) {
        Log.info("[EVENT Received] " + warning);

        List<Park> parks = Park.find("city = ?1", warning.city).list();
        parks.forEach(park -> guard.updateParkBasedOnWarning(park, warning));

        return emitter.send(parks);
    }
}
