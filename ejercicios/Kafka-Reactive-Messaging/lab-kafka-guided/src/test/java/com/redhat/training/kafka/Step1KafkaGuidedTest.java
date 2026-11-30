package com.redhat.training.kafka;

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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.endsWith;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@QuarkusTestResource(KafkaTestResourceLifecycleManager.class)
public class Step1KafkaGuidedTest {

    @Inject
    @Any
    InMemoryConnector connector;

    @BeforeEach
    void clearSinks() {
        connector.sink("orders-out").clear();
        connector.sink("vip-orders-out").clear();
        connector.sink("standard-orders-out").clear();
        connector.sink("discounted-prices-out").clear();
    }

    @Test
    @DisplayName("1. OrderCreatedDeserializer extiende ObjectMapperDeserializer<OrderCreated> y deserializa JSON")
    void testDeserializerExtendsObjectMapperDeserializer() {
        OrderCreatedDeserializer deserializer = new OrderCreatedDeserializer();
        assertTrue(ObjectMapperDeserializer.class.isAssignableFrom(OrderCreatedDeserializer.class),
                "OrderCreatedDeserializer debe extender ObjectMapperDeserializer<OrderCreated>");

        @SuppressWarnings("unchecked")
        ObjectMapperDeserializer<OrderCreated> typed = (ObjectMapperDeserializer<OrderCreated>) (Object) deserializer;
        byte[] jsonBytes = "{\"orderId\":77,\"customer\":\"Carlos\",\"amount\":550.0}".getBytes(StandardCharsets.UTF_8);
        OrderCreated result = typed.deserialize("orders-topic", jsonBytes);
        assertNotNull(result);
        assertEquals(77L, result.orderId);
        assertEquals("Carlos", result.customer);
    }

    @Test
    @DisplayName("2. POST /orders envía el evento al canal 'orders-out' usando @Channel y Emitter.send()")
    void testPostOrderEmitsToOrdersOutChannel() {
        InMemorySink<OrderCreated> ordersOut = connector.sink("orders-out");

        given()
            .contentType("application/json")
            .body("{\"orderId\":101,\"customer\":\"Alice\",\"amount\":250.0}")
        .when()
            .post("/orders")
        .then()
            .statusCode(201)
            .header("Location", endsWith("/orders/101"));

        await().until(() -> ordersOut.received().size() == 1);
        OrderCreated emitted = ordersOut.received().get(0).getPayload();
        assertEquals(101L, emitted.orderId);
        assertEquals("Alice", emitted.customer);
    }

    @Test
    @DisplayName("3. @Incoming('orders-in') usa message.getPayload(), message.ack() y enruta a vip-orders-out o standard-orders-out")
    void testRouteOrderWithMessagePayloadAndAck() {
        InMemorySource<OrderCreated> ordersIn = connector.source("orders-in");
        InMemorySink<VipNotification> vipOut = connector.sink("vip-orders-out");
        InMemorySink<StandardNotification> standardOut = connector.sink("standard-orders-out");

        // Pedido VIP (>= 1000)
        ordersIn.send(new OrderCreated(501L, "Empresa VIP", 1500.0));
        await().until(() -> vipOut.received().size() == 1);
        assertEquals("Empresa VIP", vipOut.received().get(0).getPayload().customer);

        // Pedido Estándar (< 1000)
        ordersIn.send(new OrderCreated(502L, "Cliente Normal", 80.0));
        await().until(() -> standardOut.received().size() == 1);
        assertEquals("Cliente Normal", standardOut.received().get(0).getPayload().customer);
    }

    @Test
    @DisplayName("4. @Incoming('raw-prices-in') + @Outgoing('discounted-prices-out') transforma y reenvía el precio")
    void testIncomingAndOutgoingProcessor() {
        InMemorySource<Double> rawIn = connector.source("raw-prices-in");
        InMemorySink<Double> discountedOut = connector.sink("discounted-prices-out");

        rawIn.send(200.0);
        await().until(() -> discountedOut.received().size() == 1);
        assertEquals(180.0, discountedOut.received().get(0).getPayload(), 0.01);
    }

    @Test
    @DisplayName("5. @Incoming('audit-orders-in') + @Blocking + @Transactional guarda en base de datos con Panache")
    void testIncomingWithBlockingAndTransactionalPersistsEntity() {
        InMemorySource<OrderCreated> auditIn = connector.source("audit-orders-in");

        auditIn.send(new OrderCreated(900L, "Audit Customer", 420.0));
        await().until(() -> io.quarkus.narayana.jta.QuarkusTransaction.requiringNew()
                .call(() -> OrderAuditEntity.count("orderId", 900L) == 1));
    }
}
