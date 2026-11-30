package com.redhat.training.kafka;

public class StandardNotification {
    public Long orderId;
    public String customer;

    public StandardNotification() {}

    public StandardNotification(Long orderId, String customer) {
        this.orderId = orderId;
        this.customer = customer;
    }
}
