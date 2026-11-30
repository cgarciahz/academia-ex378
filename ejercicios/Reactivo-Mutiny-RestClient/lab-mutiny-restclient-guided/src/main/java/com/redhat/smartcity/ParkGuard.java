package com.redhat.smartcity;

import java.util.List;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// TODO 3: Anota la clase como un bean CDI con ámbito de aplicación (@ApplicationScoped)
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped 
public class ParkGuard {

    // TODO 4: Inyecta el cliente HTTP "WeatherClient" usando las DOS anotaciones obligatorias:
    // - @Inject
    // - @RestClient
    @Inject 
    @RestClient
    WeatherClient weatherClient;

    // TODO 5: Usa .onItem().invoke(...) y .replaceWithVoid() sobre el Uni devuelto por weatherClient:
    // 1. Llama a: Uni<List<WeatherWarning>> stream = weatherClient.getWarningsByCity(park.city);
    // 2. Encadena:
    //      return stream
    //          .onItem()
    //          .invoke(warnings -> {
    //              for (WeatherWarning w : warnings) {
    //                  if ("Red".equals(w.level) || "Orange".equals(w.level)) {
    //                      park.status = "CLOSED";
    //                      return;
    //                  }
    //              }
    //              park.status = "OPEN";
    //          })
    //          .replaceWithVoid();
    public Uni<Void> checkWeatherForPark(Park park) {

        Uni<List<WeatherWarning>> stream =  weatherClient.getWarningsByCity(park.city);
        return stream.onItem().invoke(warnings->{

            for(WeatherWarning w: warnings){
                if("Red".equals(w.level) || "Orange".equals(w.level) ){
                    park.status ="CLOSED";
                    return;
                }
            }
            park.status = "OPEN";
        }).replaceWithVoid();





    }

    // TODO 6: Usa .onItem().transform(...) para transformar la lista Uni<List<WeatherWarning>>
    // en un texto Uni<String> con el formato:
    //   "City " + city + " has " + warnings.size() + " warnings"
    // Pista:
    //   return weatherClient.getWarningsByCity(city)
    //       .onItem()
    //       .transform(warnings -> "City " + city + " has " + warnings.size() + " warnings");
    public Uni<String> getCityWarningSummary(String city) {
        
        Uni<List<WeatherWarning>> stream =  weatherClient.getWarningsByCity(city);

       return stream.onItem().transform(warnings-> "City " + city + " has " + warnings.size() + " warnings");

    }
}
