package com.redhat.training.kafka;

import org.hibernate.query.Order;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;

// TODO 1: Haz que esta clase extienda de ObjectMapperDeserializer<OrderCreated>
// TODO 2: Crea el constructor público sin argumentos:
//   public OrderCreatedDeserializer() {
//       super(OrderCreated.class);
//   }
public class OrderCreatedDeserializer extends ObjectMapperDeserializer<OrderCreated>{

    public OrderCreatedDeserializer(){
        super(OrderCreated.class);
    }

}
