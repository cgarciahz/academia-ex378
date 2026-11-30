package com.redhat.training.kafka;

import java.util.HashMap;
import java.util.Map;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;

public class KafkaTestResourceLifecycleManager implements QuarkusTestResourceLifecycleManager {

    @Override
    public Map<String, String> start() {
        Map<String, String> env = new HashMap<>();
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("orders-in"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("raw-prices-in"));
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("audit-orders-in"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("orders-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("vip-orders-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("standard-orders-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("discounted-prices-out"));
        return env;
    }

    @Override
    public void stop() {
        InMemoryConnector.clear();
    }
}
