package com.redhat.exam;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

// TODO 6: Wire all 4 Reactive Messaging channels:
// 1. @Incoming("raw-alerts") -> @Outgoing("processed-alerts") returning "PROCESSED:" + alert
// 2. @Channel("audit-events") Emitter<String> auditEmitter
// 3. @Incoming("park-closures") (@Blocking @Transactional): find Park by name ("name", parkName),
//    set status = "CLOSED", persist, and emit "CLOSED:" + parkName to auditEmitter
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped
public class AlertProcessor {

    @Channel("audit-events")
    Emitter<String> auditEmitter;

    @Incoming("raw-alerts")
    @Outgoing("processed-alerts")
    public String enrichAlert(String alert) {
        return "PROCESSED:" + alert;
    }

    @Incoming("park-closures")
    @Transactional
    @Blocking
    public void handleClosure(String parkName) {

        Park parque = Park.find("name", parkName).firstResult();
        if (parque != null) {
            parque.status = "CLOSED";
            parque.persist();
            auditEmitter.send("CLOSED:" + parkName);
        }

        // TODO 6.3
    }
}
