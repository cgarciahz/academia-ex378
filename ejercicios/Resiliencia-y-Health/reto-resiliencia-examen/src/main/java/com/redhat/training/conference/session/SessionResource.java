package com.redhat.training.conference.session;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


import io.smallrye.faulttolerance.internal.FallbackMethod;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;

// MIRA: Acá se usa @ApplicationScoped porque mantiene estado/métricas compartidas
// (como un Gauge registrado una vez en @PostConstruct o un @CircuitBreaker) entre todas las peticiones.
@Path("/sessions")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {

    @Inject
    SessionStore sessionStore;

    @Inject
    SessionResource self;

    // TODO 3: Configure a fallback on allSessions() pointing to "allSessionsFallback"
    // and implement the method "allSessionsFallback" returning sessionStore.findAllWithoutEnrichment()
    @Fallback(fallbackMethod = "allSessionsFallback")
    @GET
    public Collection<Map<String, Object>> allSessions() {
        return sessionStore.findAll();
    }

    public Collection<Map<String, Object>> allSessionsFallback() {
        return sessionStore.findAllWithoutEnrichment();
    }


    // TODO 4: On retrieveSession(String sessionId):
    //   - Configure a Circuit Breaker with requestVolumeThreshold = 2, failureRatio = 1, and delay = 30000
    //   - Configure a Fallback pointing to "retrieveSessionFallback"
    //   - Implement "retrieveSessionFallback(String sessionId)" returning:
    //       sessionStore.findByIdWithoutEnrichment(sessionId).map(s -> Response.ok(s).build()).orElseThrow(NotFoundException::new);
    @GET
    @Path("/{sessionId}")
    @CircuitBreaker(requestVolumeThreshold = 2, failureRatio = 1, delay = 30000)
    @Fallback(fallbackMethod = "retrieveSessionFallback")
    public Response retrieveSession(@PathParam("sessionId") String sessionId) {
        return sessionStore.findById(sessionId)
                .map(s -> Response.ok(s).build())
                .orElseThrow(NotFoundException::new);
    }

    public Response retrieveSessionFallback(@PathParam("sessionId") String sessionId) {
        return sessionStore.findByIdWithoutEnrichment(sessionId).map(s -> Response.ok(s).build()).orElseThrow(NotFoundException::new);
    }


    @GET
    @Path("/{sessionId}/speakers")
    public Response sessionSpeakers(@PathParam("sessionId") String sessionId) {
        Optional<Map<String, Object>> session;
        try {
            session = self.findSessionSpeakers(sessionId);
        } catch (TimeoutException e) {
            session = sessionStore.findByIdWithoutEnrichment(sessionId);
        }
        return session.map(s -> Response.ok(s).build()).orElseThrow(NotFoundException::new);
    }

    // TODO 5: Limit the execution time of findSessionSpeakers to 500 milliseconds using MicroProfile Fault Tolerance
    @Timeout(500)
    public Optional<Map<String, Object>> findSessionSpeakers(String sessionId) {
        return sessionStore.findByIdSlow(sessionId);
    }

    // TODO 6: Configure a Retry policy on updateSessionSpeaker with:
    //   - maxRetries = 10
    //   - delay = 50
    //   - retryOn = InternalServerErrorException.class
    @Retry(maxRetries = 10, delay = 50, retryOn = InternalServerErrorException.class)
    @PUT
    @Path("/{sessionId}/speakers")
    public Response updateSessionSpeaker(@PathParam("sessionId") String sessionId) {
        return sessionStore.findByIdMaybeFail(sessionId)
                .map(s -> Response.ok(s).build())
                .orElseThrow(NotFoundException::new);
    }
}
