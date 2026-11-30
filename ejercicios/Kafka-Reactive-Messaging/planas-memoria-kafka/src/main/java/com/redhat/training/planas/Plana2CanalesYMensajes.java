package com.redhat.training.planas;

import java.util.concurrent.CompletionStage;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

/**
 * ============================================================================
 * PLANA 2: @Channel + Emitter, @Incoming + Message.ack(), @Outgoing y @Blocking
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) Inyectar un Emitter en un campo:
 *    @Channel("nombre-canal")
 *    Emitter<Tipo> miEmitter;
 *    // y para enviar: miEmitter.send(dato);
 *
 * 2) Recibir Message<T>, sacar payload y confirmar con ack():
 *    @Incoming("nombre-canal")
 *    public CompletionStage<Void> metodo(Message<Tipo> msg) {
 *        Tipo dato = msg.getPayload();
 *        ...
 *        return msg.ack();
 *    }
 *
 * 3) Transformar de un canal a otro:
 *    @Incoming("canal-entrada")
 *    @Outgoing("canal-salida")
 *    public TipoSalida transformar(TipoEntrada dato) {
 *        return ...;
 *    }
 *
 * 4) Recibir de Kafka y guardar en Panache:
 *    @Incoming("canal-bd")
 *    @Blocking
 *    @Transactional
 *    public void guardar(Tipo dato) {
 *        entidad.persist();
 *    }
 */
// TODO P2.0: Anota esta clase con @ApplicationScoped
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped 
public class Plana2CanalesYMensajes {

    // ========================================================================
    // BLOQUE A: 3 Repeticiones de @Channel("...") + Emitter<T>
    // ========================================================================

    // TODO P2.1: Anota con @Channel("canal-pagos-out")
    @Channel("canal-pagos-out")
    Emitter<String> emisorPagos;

    // TODO P2.2: Anota con @Channel("canal-alertas-out")
    @Channel("canal-alertas-out")
    Emitter<String> emisorAlertas; 

    // TODO P2.3: Anota con @Channel("canal-correos-out")
    @Channel("canal-correos-out")
    Emitter<String> emisorCorreos;

    public void dispararLosTres(String texto) {
        // TODO P2.4: Envía "texto" por los 3 emisores usando .send(texto):
        // emisorPagos.send(texto);
        // emisorAlertas.send(texto);
        // emisorCorreos.send(texto);
        emisorPagos.send(texto);
        emisorAlertas.send(texto);
        emisorCorreos.send(texto);
    }

    // ========================================================================
    // BLOQUE B: 2 Repeticiones de @Incoming + message.getPayload() + message.ack()
    // ========================================================================

    // TODO P2.5: Anota con @Incoming("entrada-ack-1")
    // 1. Saca el String con: String texto = msg.getPayload();
    // 2. Envíalo a emisorPagos.send("ACK1:" + texto);
    // 3. Retorna: return msg.ack();
    @Incoming("entrada-ack-1")
    public CompletionStage<Void> procesarConAck1(Message<String> msg) {

        String texto = msg.getPayload();
        emisorPagos.send("ACK1:"+texto);
        return msg.ack();
    }

    // TODO P2.6: Anota con @Incoming("entrada-ack-2")
    // 1. Saca el String con: String texto = msg.getPayload();
    // 2. Envíalo a emisorAlertas.send("ACK2:" + texto);
    // 3. Retorna: return msg.ack();
    @Incoming("entrada-ack-2")
    public CompletionStage<Void> procesarConAck2(Message<String> msg) {

        String texto = msg.getPayload();

        emisorAlertas.send("ACK2:"+texto);

        return msg.ack();
    }

    // ========================================================================
    // BLOQUE C: 2 Repeticiones de @Incoming + @Outgoing en el mismo método
    // ========================================================================

    // TODO P2.7: Anota con @Incoming("palabras-in") y @Outgoing("palabras-mayus-out")
    // y retorna palabra.toUpperCase();
    @Incoming("palabras-in")
    @Outgoing("palabras-mayus-out")
    public String convertirAMayusculas(String palabra) {
        return palabra.toUpperCase();
    }

    // TODO P2.8: Anota con @Incoming("numeros-in") y @Outgoing("numeros-dobles-out")
    // y retorna numero * 2;
    @Incoming("numeros-in")
    @Outgoing("numeros-dobles-out")
    public int duplicarNumero(int numero) {
        return numero*2;
    }

    // ========================================================================
    // BLOQUE D: Repetición del Trío @Incoming + @Blocking + @Transactional
    // ========================================================================

    // TODO P2.9: Anota este método con las 3 anotaciones:
    //   @Incoming("guardar-bd-in")
    //   @Blocking
    //   @Transactional
    // Y adentro guarda en base de datos:
    //   new RegistroEvento("KAFKA", texto).persist();
    @Incoming("guardar-bd-in")
    @Blocking 
    @Transactional
    public void guardarEnBaseDeDatos(String texto) {
        new RegistroEvento("KAFKA", texto).persist();;

    }
}
