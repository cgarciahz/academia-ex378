package com.redhat.training.planas;

import java.util.HashMap;
import java.util.Map;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;

public class PlanasKafkaLifecycleManager implements QuarkusTestResourceLifecycleManager {
    @Override
    public Map<String, String> start() {
        Map<String, String> env = new HashMap<>();
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("canal-pagos-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("canal-alertas-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("canal-correos-out"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("entrada-ack-1"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("entrada-ack-2"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("palabras-in"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("palabras-mayus-out"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("numeros-in"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("numeros-dobles-out"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("guardar-bd-in"));
        return env;
    }

    @Override
    public void stop() {
        InMemoryConnector.clear();
    }
}
