package com.redhat.smartcity;

import java.net.URI;
import java.util.List;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// TODO 12: Registra esta clase como un bean CDI con ámbito de aplicación (@ApplicationScoped)
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class FlightControlService {

    // TODO 12.1: Inyecta el cliente HTTP "FlightClient" usando @Inject y @RestClient
    @Inject 
    @RestClient
    FlightClient flightClient;

    // TODO 13: Practica crear un Uni<String> y un Uni<Void> desde cero en memoria:
    // - En createInstantAlert(String msg): retorna Uni.createFrom().item("ALERT: " + msg);
    // - En acknowledgeAlert(): retorna Uni.createFrom().voidItem();
    public Uni<String> createInstantAlert(String msg) {

        Uni<String> retorno = Uni.createFrom().item("ALERT: "+ msg);

        return retorno;
    }

    public Uni<Void> acknowledgeAlert() {

        return Uni.createFrom().voidItem();
    }

    // TODO 14: Practica .onItem().transform(...) para extraer un solo campo:
    // - Llama a flightClient.getStatusByCode(flightCode) (que devuelve Uni<FlightStatus>)
    // - Usa .onItem().transform(flight -> flight.delayMinutes) para devolver Uni<Integer>

    public Uni<Integer> getFlightDelayMinutes(String flightCode) {

        Uni<Integer> codigo = flightClient.getStatusByCode(flightCode).onItem()
                                .transform(vuelo -> vuelo.delayMinutes);

        return codigo;
    }

    // TODO 15: Practica .onItem().transform(...) para construir un Response HTTP 201 Created:
    // - Llama a flightClient.getStatusByCode(flightCode)
    // - Usa .onItem().transform(flight ->
    //       Response.created(URI.create("/control/tickets/" + flight.code))
    //               .header("gate", flight.gate)
    //               .entity(flight)
    //               .build()
    //   );

    public Uni<Response> registerFlightTicket(String flightCode) {

        return flightClient.getStatusByCode(flightCode)
                            .onItem()
                            .transform(vuelo-> 
                                   Response.created(URI.create("/control/tickets/"+vuelo.code))
                                   .header("gate", vuelo.gate)
                                   .entity(vuelo)
                                    .build()
                            );


        
    }

    // TODO 16: Practica .onItem().invoke(...) + .replaceWithVoid():
    // - Llama a flightClient.getFlightsByCity(board.city)
    // - Usa .onItem().invoke(flights -> { ... }) para recorrer la lista "flights":
    //     Cuenta cuántos vuelos tienen w.delayMinutes > 30
    //     Asigna ese total a board.delayedCount
    //     Asigna board.alertActive = (board.delayedCount > 0)
    // - Cierra la cadena con .replaceWithVoid() para retornar Uni<Void>
    public Uni<Void> auditAirportDelays(AirportBoard board) {

        return flightClient.getFlightsByCity(board.city).onItem().invoke(

            vuelos ->  {
                
                long contarVuelos = vuelos.stream().filter(vuelo -> vuelo.delayMinutes>30).count();
                board.delayedCount = (int)contarVuelos;
                board.alertActive = (board.delayedCount>0);

            }

        ).replaceWithVoid();        
    }

    // TODO 17: Practica .onFailure().recoverWithItem(...):
    // Cuando el servidor remoto falla (por ejemplo con el código "ERR999"),
    // queremos recuperar el flujo devolviendo un FlightStatus por defecto sin lanzar error:
    // - Llama a flightClient.getStatusByCode(flightCode)
    // - Encadena:
    //     .onFailure()
    //     .recoverWithItem(new FlightStatus(flightCode, "NONE", 0, "FALLBACK_SAFE"))

    public Uni<FlightStatus> getStatusSafe(String flightCode) {

        return flightClient.getStatusByCode(flightCode).onFailure().recoverWithItem(

            new FlightStatus(flightCode,"NONE", 0, "FALLBACK_SAFE")
        );

        
    }
}
