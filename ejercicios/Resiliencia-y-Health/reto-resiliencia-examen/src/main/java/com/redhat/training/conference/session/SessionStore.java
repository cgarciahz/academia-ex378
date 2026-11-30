package com.redhat.training.conference.session;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.inject.Singleton;
import jakarta.ws.rs.InternalServerErrorException;

@Singleton
public class SessionStore {

    public boolean simulateRemoteFailure = true;
    public int retryCounter = 1;
    public int circuitCalls = 0;

    private final Map<String, Map<String, Object>> sessions = new ConcurrentHashMap<>(Map.of(
        "s-1-1", Map.of("id", "s-1-1", "title", "Quarkus Resiliency", "speakers", List.of("Emmanuel"))
    ));

    public Collection<Map<String, Object>> findAll() {
        if (simulateRemoteFailure) {
            throw new InternalServerErrorException("Remote SpeakerService down");
        }
        return sessions.values();
    }

    public Collection<Map<String, Object>> findAllWithoutEnrichment() {
        return sessions.values();
    }

    public Optional<Map<String, Object>> findById(String sessionId) {
        circuitCalls++;
        if (simulateRemoteFailure) {
            throw new InternalServerErrorException("Remote SpeakerService down");
        }
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public Optional<Map<String, Object>> findByIdSlow(String sessionId) {
        try {
            Thread.sleep(700);
        } catch (InterruptedException e) {}
        return Optional.empty();
    }

    public Optional<Map<String, Object>> findByIdWithoutEnrichment(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public Optional<Map<String, Object>> findByIdMaybeFail(String sessionId) {
        if (retryCounter % 4 == 0) {
            return Optional.ofNullable(sessions.get(sessionId));
        }
        retryCounter++;
        throw new InternalServerErrorException("Temporary glitch, please retry");
    }
}
