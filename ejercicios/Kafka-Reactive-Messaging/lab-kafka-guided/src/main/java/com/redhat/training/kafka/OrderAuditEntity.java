package com.redhat.training.kafka;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class OrderAuditEntity extends PanacheEntity {
    public Long orderId;
    public String customer;
    public double amount;

    public OrderAuditEntity() {}

    public OrderAuditEntity(Long orderId, String customer, double amount) {
        this.orderId = orderId;
        this.customer = customer;
        this.amount = amount;
    }
}
