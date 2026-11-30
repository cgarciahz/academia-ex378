package com.redhat.training;

import java.util.concurrent.CompletionStage;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;

import jakarta.enterprise.context.ApplicationScoped;


// TODO: Register this class as an application-scoped CDI bean
// MIRA: Acá se usa @ApplicationScoped porque los procesadores de Reactive Messaging
// deben ser singletons compartidos durante toda la vida de la aplicación (no hay contexto HTTP).
@ApplicationScoped 
public class NewSpeakersProcessor {

    // TODO: Bind this Emitter to the outgoing channel "employees-out"
    @Channel("employees-out")
    Emitter<EmployeeSignedUp> employeeEmitter;

    // TODO: Bind this Emitter to the outgoing channel "upstream-members-out"
    @Channel("upstream-members-out")
    Emitter<UpstreamMemberSignedUp> upstreamEmitter;

    // TODO: Consume messages from channel "new-speakers-in":
    //   - Extract the SpeakerWasCreated payload from the message
    //   - If affiliation == Affiliation.RED_HAT, send new EmployeeSignedUp(event.id, event.fullName, event.email) to employeeEmitter
    //   - Else if affiliation == Affiliation.GNOME_FOUNDATION, send new UpstreamMemberSignedUp(event.id, event.fullName, event.email) to upstreamEmitter
    //   - Acknowledge the message and return the resulting CompletionStage<Void>
    @Incoming("new-speakers-in")    
    public CompletionStage<Void> sendEventNotifications(Message<SpeakerWasCreated> message) {


        SpeakerWasCreated speaker = message.getPayload();

        if(speaker.affiliation == Affiliation.RED_HAT){
            employeeEmitter.send(new EmployeeSignedUp(speaker.id, speaker.fullName, speaker.email));
        }else if (speaker.affiliation == Affiliation.GNOME_FOUNDATION ){
            upstreamEmitter.send(new UpstreamMemberSignedUp(speaker.id, speaker.fullName, speaker.email));
        }

        return message.ack();

        
    }
}
