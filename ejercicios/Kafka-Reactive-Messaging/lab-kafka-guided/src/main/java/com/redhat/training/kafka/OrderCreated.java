package com.redhat.training.kafka;

public class OrderCreated {
    public Long orderId;
    public String customer;
    public double amount;

    public OrderCreated() {}

    public OrderCreated(Long orderId, String customer, double amount) {
        this.orderId = orderId;
        this.customer = customer;
        this.amount = amount;
    }
}
