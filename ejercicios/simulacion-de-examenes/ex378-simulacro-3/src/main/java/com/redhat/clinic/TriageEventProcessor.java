package com.redhat.clinic;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

// TODO 7: Wire all 4 Reactive Messaging channels:
// 1. @Incoming("triage-intake") -> @Outgoing("triage-priority"): return "PRIORITY:" + caseId
// 2. @Channel("discharge-audit") Emitter<String> auditEmitter
// 3. @Incoming("patient-discharges") with @Blocking and @Transactional:
//    call Patient.dischargeByRecordCode(recordCode);
//    if updated > 0, emit "DISCHARGED:" + recordCode to auditEmitter
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped
public class TriageEventProcessor {

    Emitter<String> auditEmitter;

    public String classifyCase(String caseId) {
        return "PRIORITY:" + caseId;
    }

    public void processDischarge(String recordCode) {
        // TODO 7.3
    }
}
