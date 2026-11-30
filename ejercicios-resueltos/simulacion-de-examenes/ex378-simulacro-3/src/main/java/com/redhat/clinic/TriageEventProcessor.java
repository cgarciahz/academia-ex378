package com.redhat.clinic;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no tienen contexto HTTP).
@ApplicationScoped
public class TriageEventProcessor {

    @Inject
    @Channel("discharge-audit")
    Emitter<String> auditEmitter;

    @Incoming("triage-intake")
    @Outgoing("triage-priority")
    public String classifyCase(String caseId) {
        return "PRIORITY:" + caseId;
    }

    @Incoming("patient-discharges")
    @Blocking
    @Transactional
    public void processDischarge(String recordCode) {
        int updated = Patient.dischargeByRecordCode(recordCode);
        if (updated > 0) {
            auditEmitter.send("DISCHARGED:" + recordCode);
        }
    }
}
