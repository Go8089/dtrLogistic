package com.dtrLogistic.payment;

import java.math.BigDecimal;

public interface PaymentGateway {

    GatewayOrder createOrder(
            Long paymentId,
            BigDecimal amount,
            String currency
    );

    boolean verifyPayment(
            String gatewayOrderId,
            String gatewayPaymentId,
            String signature
    );

    GatewayPayment fetchPayment(String gatewayPaymentId);

    boolean verifyWebhookSignature(
            String payload,
            String signature
    );

    GatewayRefund createRefund(
            String gatewayPaymentId,
            BigDecimal amount,
            String currency,
            String receipt
    );

    String getPublicKey();
}