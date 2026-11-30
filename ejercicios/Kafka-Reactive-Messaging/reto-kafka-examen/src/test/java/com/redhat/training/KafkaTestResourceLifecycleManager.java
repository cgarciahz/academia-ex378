package com.redhat.training;

import java.util.HashMap;
import java.util.Map;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;

public class KafkaTestResourceLifecycleManager implements QuarkusTestResourceLifecycleManager {

    @Override
    public Map<String, String> start() {
        Map<String, String> env = new HashMap<>();
        env.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("new-speakers-in"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("new-speakers-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("employees-out"));
        env.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("upstream-members-out"));
        return env;
    }

    @Override
    public void stop() {
        InMemoryConnector.clear();
    }
}
