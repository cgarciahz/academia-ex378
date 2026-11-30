package com.redhat.training.planas;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@QuarkusTestResource(PlanasKafkaLifecycleManager.class)
public class PlanasMemoriaTest {

    @Inject
    Plana2CanalesYMensajes plana2;

    @Inject
    @Any
    InMemoryConnector connector;

    @BeforeEach
    void limpiar() {
        connector.sink("canal-pagos-out").clear();
        connector.sink("canal-alertas-out").clear();
        connector.sink("canal-correos-out").clear();
        connector.sink("palabras-mayus-out").clear();
        connector.sink("numeros-dobles-out").clear();
    }

    @Test
    @DisplayName("Plana 1: Los 3 Deserializers extienden ObjectMapperDeserializer<T>")
    void testPlana1Deserializers() {
        assertTrue(ObjectMapperDeserializer.class.isAssignableFrom(Plana1Deserializers.PagoDeserializer.class));
        assertTrue(ObjectMapperDeserializer.class.isAssignableFrom(Plana1Deserializers.AlertaDeserializer.class));
        assertTrue(ObjectMapperDeserializer.class.isAssignableFrom(Plana1Deserializers.RegistroDeserializer.class));
        assertNotNull(new Plana1Deserializers.PagoDeserializer());
        assertNotNull(new Plana1Deserializers.AlertaDeserializer());
        assertNotNull(new Plana1Deserializers.RegistroDeserializer());
    }

    @Test
    @DisplayName("Plana 2A: Los 3 @Channel + Emitter envían mensajes con .send()")
    void testPlana2ChannelEmitters() {
        plana2.dispararLosTres("HOLA");
        await().until(() -> connector.sink("canal-pagos-out").received().size() == 1);
        await().until(() -> connector.sink("canal-alertas-out").received().size() == 1);
        await().until(() -> connector.sink("canal-correos-out").received().size() == 1);
    }

    @Test
    @DisplayName("Plana 2B: @Incoming + message.getPayload() + message.ack()")
    void testPlana2IncomingMessageAck() {
        connector.source("entrada-ack-1").send("test1");
        connector.source("entrada-ack-2").send("test2");

        await().until(() -> connector.sink("canal-pagos-out").received().size() == 1);
        await().until(() -> connector.sink("canal-alertas-out").received().size() == 1);
        assertEquals("ACK1:test1", connector.sink("canal-pagos-out").received().get(0).getPayload());
        assertEquals("ACK2:test2", connector.sink("canal-alertas-out").received().get(0).getPayload());
    }

    @Test
    @DisplayName("Plana 2C: @Incoming + @Outgoing transforma mensajes")
    void testPlana2IncomingOutgoing() {
        connector.source("palabras-in").send("quarkus");
        connector.source("numeros-in").send(21);

        await().until(() -> connector.sink("palabras-mayus-out").received().size() == 1);
        await().until(() -> connector.sink("numeros-dobles-out").received().size() == 1);
        assertEquals("QUARKUS", connector.sink("palabras-mayus-out").received().get(0).getPayload());
        assertEquals(42, connector.sink("numeros-dobles-out").received().get(0).getPayload());
    }

    @Test
    @DisplayName("Plana 2D: @Incoming + @Blocking + @Transactional guarda en base de datos")
    void testPlana2IncomingBlockingTransactional() {
        connector.source("guardar-bd-in").send("guardado-ok");
        await().until(() -> io.quarkus.narayana.jta.QuarkusTransaction.requiringNew()
                .call(() -> RegistroEvento.count("texto", "guardado-ok") == 1));
    }
}
