package com.dtrLogistic.payment;

import java.math.BigDecimal;

public class GatewayPayment {

    private final String paymentId;
    private final String orderId;
    private final BigDecimal amount;
    private final String currency;
    private final String status;

    public GatewayPayment(
            String paymentId,
            String orderId,
            BigDecimal amount,
            String currency,
            String status
    ) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }
}