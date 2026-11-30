package com.redhat.smartcity;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ApplicationPath;

// TODO: Register this class as an application-scoped CDI bean
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped 
public class ParkGuard {

    // TODO: Inject the WeatherService REST Client
    @Inject
    @RestClient 
    WeatherService weatherService;

    // TODO: Call weatherService.getWarningsByCity(park.city).
    // When the item arrives, invoke a callback that sets park.status = "CLOSED" if any warning has level "Red" or "Orange",
    // otherwise sets park.status = "OPEN".
    // Finally, replace the Uni item with Void so the method returns Uni<Void>.
    //tabien revise la ayuda, creo que necesito practicar las funciones de flecha
    public Uni<Void> checkWeatherForPark(Park park) {

        //invoke usa las {} llave -> {}

        return weatherService.getWarningsByCity(park.city).onItem().invoke(alertas -> {

            if(alertas.stream().anyMatch(w-> "Red".equals(w.level) || "Orange".equals(w.level) ) ){
                park.status="CLOSED";
            }else park.status="OPEN";

            

        }).replaceWithVoid();


        
    }
}
