package com.redhat.logistics;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

// TODO 8: Wire all 4 Reactive Messaging channels:
// 1. @Incoming("incoming-orders") -> @Outgoing("validated-orders"): return "VALIDATED:" + orderId
// 2. @Channel("dispatch-audit") Emitter<String> auditEmitter
// 3. @Incoming("shipment-updates") with @Blocking and @Transactional:
//    find Shipment via Shipment.findByTrackingCode(trackingCode),
//    if present: set status = "DELIVERED" (dirty-checked in transaction) and emit "DELIVERED:" + trackingCode to auditEmitter
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped
public class LogisticsEventProcessor {

    @Channel("dispatch-audit")
    Emitter<String> auditEmitter;

    @Incoming("incoming-orders")
    @Outgoing("validated-orders")
    public String validateOrder(String orderId) {
        return "VALIDATED:" + orderId;
    }

    @Incoming("shipment-updates")
    @Transactional
    @Blocking
    public void processShipmentUpdate(String trackingCode) {

        var busqueda = Shipment.findByTrackingCode(trackingCode);

        if (busqueda.isPresent()) {
            var ship = busqueda.get();            
                auditEmitter.send("DELIVERED:" + trackingCode);
                ship.status= "DELIVERED";
            
        }

        // TODO 8.3
    }
}
