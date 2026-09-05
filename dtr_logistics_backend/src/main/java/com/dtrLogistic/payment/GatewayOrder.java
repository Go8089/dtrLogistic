package com.dtrLogistic.payment;

public class GatewayOrder {

    private final String orderId;

    public GatewayOrder(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }
}