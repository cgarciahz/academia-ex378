package com.redhat.training;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;

// TODO: Make this class a Jackson ObjectMapperDeserializer for SpeakerWasCreated
public class SpeakerWasCreatedDeserializer  extends ObjectMapperDeserializer<SpeakerWasCreated>{

    public SpeakerWasCreatedDeserializer(){
        super(SpeakerWasCreated.class);
    }

}
