package com.redhat.training.kafka;

public class VipNotification {
    public Long orderId;
    public String customer;
    public double amount;

    public VipNotification() {}

    public VipNotification(Long orderId, String customer, double amount) {
        this.orderId = orderId;
        this.customer = customer;
        this.amount = amount;
    }
}
