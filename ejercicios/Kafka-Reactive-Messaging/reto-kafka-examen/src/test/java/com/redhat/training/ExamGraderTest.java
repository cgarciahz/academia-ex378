package com.redhat.training;

import java.nio.charset.StandardCharsets;
import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;
import io.smallrye.reactive.messaging.memory.InMemorySource;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.endsWith;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@QuarkusTestResource(KafkaTestResourceLifecycleManager.class)
public class ExamGraderTest {

    @Inject
    @Any
    InMemoryConnector connector;

    @BeforeEach
    void clear() {
        connector.sink("new-speakers-out").clear();
        connector.sink("employees-out").clear();
        connector.sink("upstream-members-out").clear();
    }

    @Test
    void testSpeakerWasCreatedDeserializer() {
        SpeakerWasCreatedDeserializer d = new SpeakerWasCreatedDeserializer();
        assertTrue(ObjectMapperDeserializer.class.isAssignableFrom(SpeakerWasCreatedDeserializer.class));
        @SuppressWarnings("unchecked")
        ObjectMapperDeserializer<SpeakerWasCreated> typed = (ObjectMapperDeserializer<SpeakerWasCreated>) (Object) d;
        byte[] bytes = "{\"id\":10,\"fullName\":\"Linus\",\"affiliation\":\"RED_HAT\",\"email\":\"linus@redhat.com\"}".getBytes(StandardCharsets.UTF_8);
        SpeakerWasCreated event = typed.deserialize("speaker-was-created", bytes);
        assertEquals(10L, event.id);
        assertEquals(Affiliation.RED_HAT, event.affiliation);
    }

    @Test
    void testPostSpeakerEmitsToNewSpeakersOut() {
        InMemorySink<SpeakerWasCreated> out = connector.sink("new-speakers-out");

        given()
            .contentType("application/json")
            .body("{\"id\":25,\"fullName\":\"Ada\",\"affiliation\":\"RED_HAT\",\"email\":\"ada@redhat.com\"}")
        .when()
            .post("/speakers")
        .then()
            .statusCode(201)
            .header("Location", endsWith("/speakers/25"));

        await().until(() -> out.received().size() == 1);
        assertEquals("Ada", out.received().get(0).getPayload().fullName);
    }

    @Test
    void testRedHatSpeakerRoutesToEmployeesOut() {
        InMemorySource<SpeakerWasCreated> in = connector.source("new-speakers-in");
        InMemorySink<EmployeeSignedUp> empOut = connector.sink("employees-out");

        in.send(new SpeakerWasCreated(1L, "Carlos Garcia", Affiliation.RED_HAT, "carlos@redhat.com"));

        await().until(() -> empOut.received().size() == 1);
        EmployeeSignedUp payload = empOut.received().get(0).getPayload();
        assertEquals(1L, payload.speakerId);
        assertEquals("Carlos Garcia", payload.fullName);
        assertEquals("carlos@redhat.com", payload.email);
    }

    @Test
    void testGnomeSpeakerRoutesToUpstreamMembersOut() {
        InMemorySource<SpeakerWasCreated> in = connector.source("new-speakers-in");
        InMemorySink<UpstreamMemberSignedUp> upOut = connector.sink("upstream-members-out");

        in.send(new SpeakerWasCreated(2L, "Noelia", Affiliation.GNOME_FOUNDATION, "noelia@gnome.org"));

        await().until(() -> upOut.received().size() == 1);
        UpstreamMemberSignedUp payload = upOut.received().get(0).getPayload();
        assertEquals(2L, payload.speakerId);
        assertEquals("Noelia", payload.fullName);
        assertEquals("noelia@gnome.org", payload.email);
    }

    @Test
    void testApplicationPropertiesKafkaConfiguration() throws Exception {
        java.util.Properties props = new java.util.Properties();
        try (java.io.InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.properties")) {
            assertNotNull(is, "application.properties debe existir");
            props.load(is);
        }

        // Validar Incoming channel: new-speakers-in
        assertEquals("smallrye-kafka", props.getProperty("mp.messaging.incoming.new-speakers-in.connector"));
        assertEquals("speaker-was-created", props.getProperty("mp.messaging.incoming.new-speakers-in.topic"));
        assertEquals("earliest", props.getProperty("mp.messaging.incoming.new-speakers-in.auto.offset.reset"));
        String deserializerClass = props.getProperty("mp.messaging.incoming.new-speakers-in.value.deserializer");
        assertEquals("com.redhat.training.SpeakerWasCreatedDeserializer", deserializerClass);
        assertNotNull(Class.forName(deserializerClass), "La clase del deserializer debe existir con ese paquete exacto");

        // Validar Outgoing channels: new-speakers-out, employees-out, upstream-members-out
        String expectedSerializer = "io.quarkus.kafka.client.serialization.ObjectMapperSerializer";
        assertNotNull(Class.forName(expectedSerializer));

        assertEquals("smallrye-kafka", props.getProperty("mp.messaging.outgoing.new-speakers-out.connector"));
        assertEquals("speaker-was-created", props.getProperty("mp.messaging.outgoing.new-speakers-out.topic"));
        assertEquals(expectedSerializer, props.getProperty("mp.messaging.outgoing.new-speakers-out.value.serializer"));

        assertEquals("smallrye-kafka", props.getProperty("mp.messaging.outgoing.employees-out.connector"));
        assertEquals("employees-signed-up", props.getProperty("mp.messaging.outgoing.employees-out.topic"));
        assertEquals(expectedSerializer, props.getProperty("mp.messaging.outgoing.employees-out.value.serializer"));

        assertEquals("smallrye-kafka", props.getProperty("mp.messaging.outgoing.upstream-members-out.connector"));
        assertEquals("upstream-members-signed-up", props.getProperty("mp.messaging.outgoing.upstream-members-out.topic"));
        assertEquals(expectedSerializer, props.getProperty("mp.messaging.outgoing.upstream-members-out.value.serializer"));
    }
}
