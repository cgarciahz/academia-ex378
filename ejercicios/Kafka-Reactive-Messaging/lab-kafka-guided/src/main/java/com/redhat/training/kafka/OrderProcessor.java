package com.redhat.training.kafka;

import java.util.concurrent.CompletionStage;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

// TODO 5: Anota la clase con @ApplicationScoped (toda clase con @Incoming / @Outgoing debe ser @ApplicationScoped)
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped 
public class OrderProcessor {

    // TODO 6: Inyecta el Emitter para el canal "vip-orders-out":
    //   @Channel("vip-orders-out")
    @Channel("vip-orders-out")
    Emitter<VipNotification> vipEmitter;

    // TODO 7: Inyecta el Emitter para el canal "standard-orders-out":
    //   @Channel("standard-orders-out")
    @Channel("standard-orders-out")
    Emitter<StandardNotification> standardEmitter;

    // TODO 8: Anota este método para escuchar del canal "orders-in" (@Incoming("orders-in")):
    // Dentro del método:
    //   1. Extrae el objeto OrderCreated del mensaje con: OrderCreated event = message.getPayload();
    //   2. Si event.amount >= 1000.0:
    //        vipEmitter.send(new VipNotification(event.orderId, event.customer, event.amount));
    //   3. En caso contrario (else):
    //        standardEmitter.send(new StandardNotification(event.orderId, event.customer));
    //   4. Confirma el mensaje retornando: return message.ack();


    @Incoming("orders-in")
    public CompletionStage<Void> routeOrder(Message<OrderCreated> message) {

        OrderCreated orden = message.getPayload();

        if(orden.amount > 1000.0){
            vipEmitter.send(new VipNotification(orden.orderId, orden.customer, orden.amount));
        }
        else{
            standardEmitter.send(new StandardNotification(orden.orderId, orden.customer));

        }

        return message.ack() ;
    }

    // TODO 9: Método procesador que recibe de un canal y emite a otro directamente:
    //   - Anota con @Incoming("raw-prices-in")
    //   - Anota con @Outgoing("discounted-prices-out")
    //   - Retorna price * 0.90;
    @Incoming("raw-prices-in")
    @Outgoing("discounted-prices-out")
    public double applyTenPercentDiscount(double price) {

        return price *  0.90;
    }

    // TODO 10: Consumidor que guarda en Base de Datos con Panache clásico:
    //   - Anota con @Incoming("audit-orders-in")
    //   - Anota con @Blocking (¡obligatorio porque Panache clásico bloquea el hilo!)
    //   - Anota con @Transactional (¡obligatorio para hacer persist() en la BD!)
    //   - (Opcional: @ActivateRequestContext si usas sesión sin transacción)
    //   - Dentro del método:
    //       OrderAuditEntity audit = new OrderAuditEntity(event.orderId, event.customer, event.amount);
    //       audit.persist();
    @Incoming("audit-orders-in")
    @Blocking 
    @Transactional 
    public void persistOrderAudit(OrderCreated event) {

        OrderAuditEntity orden = new OrderAuditEntity(event.orderId, event.customer, event.amount);
        orden.persist();

    }
}
