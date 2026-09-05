package com.dtrLogistic.payment;

import com.dtrLogistic.config.PaymentGatewayProperties;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class RazorpayGateway implements PaymentGateway {

    private final PaymentGatewayProperties properties;
    private final RazorpayClient razorpayClient;

    public RazorpayGateway(PaymentGatewayProperties properties) {

        this.properties = properties;

        if (properties.getKeyId() == null ||
                properties.getKeyId().isBlank()) {
            throw new IllegalStateException(
                    "Payment gateway key ID is not configured"
            );
        }

        if (properties.getKeySecret() == null ||
                properties.getKeySecret().isBlank()) {
            throw new IllegalStateException(
                    "Payment gateway secret is not configured"
            );
        }

        try {
            this.razorpayClient = new RazorpayClient(
                    properties.getKeyId(),
                    properties.getKeySecret()
            );
        } catch (RazorpayException e) {
            throw new IllegalStateException(
                    "Unable to initialize payment gateway",
                    e
            );
        }
    }

    @Override
    public GatewayOrder createOrder(
            Long paymentId,
            BigDecimal amount,
            String currency
    ) {

        if (paymentId == null) {
            throw new IllegalArgumentException(
                    "Payment ID is required"
            );
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        if (currency == null ||
                currency.isBlank()) {
            throw new IllegalArgumentException(
                    "Currency is required"
            );
        }

        /*
         * Razorpay expects the amount in the smallest
         * currency unit.
         *
         * ₹299.00 -> 29900 paise
         */
        long amountInSmallestUnit = amount
                .setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact();

        JSONObject orderRequest = new JSONObject();

        orderRequest.put(
                "amount",
                amountInSmallestUnit
        );

        orderRequest.put(
                "currency",
                currency.toUpperCase()
        );

        /*
         * Our internal payment ID is used as the receipt.
         *
         * Do not put sensitive customer information here.
         */
        orderRequest.put(
                "receipt",
                "payment_" + paymentId
        );

        try {

            Order order =
                    razorpayClient.orders.create(orderRequest);

            String gatewayOrderId =
                    order.get("id");

            if (gatewayOrderId == null ||
                    gatewayOrderId.isBlank()) {

                throw new IllegalStateException(
                        "Payment gateway returned an invalid order ID"
                );
            }

            return new GatewayOrder(gatewayOrderId);

        } catch (RazorpayException e) {

            /*
             * Do not log the secret or complete gateway
             * credentials here.
             */
            throw new IllegalStateException(
                    "Unable to create payment gateway order",
                    e
            );
        }
    }

    @Override
    public boolean verifyPayment(
            String gatewayOrderId,
            String gatewayPaymentId,
            String signature
    ) {

        if (gatewayOrderId == null ||
                gatewayOrderId.isBlank()) {
            return false;
        }

        if (gatewayPaymentId == null ||
                gatewayPaymentId.isBlank()) {
            return false;
        }

        if (signature == null ||
                signature.isBlank()) {
            return false;
        }

        JSONObject attributes = new JSONObject();

        attributes.put(
                "razorpay_order_id",
                gatewayOrderId
        );

        attributes.put(
                "razorpay_payment_id",
                gatewayPaymentId
        );

        attributes.put(
                "razorpay_signature",
                signature
        );

        try {

            return Utils.verifyPaymentSignature(
                    attributes,
                    properties.getKeySecret()
            );

        } catch (RazorpayException e) {

            return false;
        }
    }

    @Override
    public boolean verifyWebhookSignature(
            String payload,
            String signature
    ) {

        if (payload == null ||
                payload.isBlank()) {
            return false;
        }

        if (signature == null ||
                signature.isBlank()) {
            return false;
        }

        if (properties.getWebhookSecret() == null ||
                properties.getWebhookSecret().isBlank()) {
            throw new IllegalStateException(
                    "Webhook secret is not configured"
            );
        }

        try {

            Utils.verifyWebhookSignature(
                    payload,
                    signature,
                    properties.getWebhookSecret()
            );

            return true;

        } catch (RazorpayException e) {

            return false;
        }
    }
    @Override
public String getPublicKey() {
    return properties.getKeyId();
}
@Override
public GatewayPayment fetchPayment(
        String gatewayPaymentId
) {

    if (gatewayPaymentId == null ||
            gatewayPaymentId.isBlank()) {

        throw new IllegalArgumentException(
                "Gateway payment ID is required"
        );
    }

    try {

        com.razorpay.Payment razorpayPayment =
                razorpayClient.payments.fetch(
                        gatewayPaymentId
                );

        String orderId =
                razorpayPayment.get("order_id");

        long amountInPaise =
                razorpayPayment.get("amount");

        String currency =
                razorpayPayment.get("currency");

        String status =
                razorpayPayment.get("status");

        BigDecimal amount =
                BigDecimal.valueOf(amountInPaise)
                        .movePointLeft(2);

        return new GatewayPayment(
                gatewayPaymentId,
                orderId,
                amount,
                currency,
                status
        );

    } catch (RazorpayException e) {

        throw new IllegalStateException(
                "Unable to fetch payment from gateway",
                e
        );
    }
}

@Override
public GatewayRefund createRefund(
        String gatewayPaymentId,
        BigDecimal amount,
        String currency,
        String receipt
) {

    if (gatewayPaymentId == null || gatewayPaymentId.isBlank()) {
        throw new IllegalArgumentException(
                "Gateway payment ID is required"
        );
    }

    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
                "Refund amount must be greater than zero"
        );
    }

    if (currency == null || currency.isBlank()) {
        throw new IllegalArgumentException(
                "Currency is required"
        );
    }

    try {

        long amountInPaise = amount
                .setScale(2, java.math.RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact();

        JSONObject request = new JSONObject();

        request.put("amount", amountInPaise);
        request.put("currency", currency);

        if (receipt != null && !receipt.isBlank()) {
            request.put("receipt", receipt);
        }

        Refund razorpayRefund =
                razorpayClient.payments.refund(
                        gatewayPaymentId,
                        request
                );

        String refundId = razorpayRefund.get("id");
        String paymentId = razorpayRefund.get("payment_id");

        long refundAmountPaise =
                ((Number) razorpayRefund.get("amount")).longValue();

        BigDecimal refundAmount =
                BigDecimal.valueOf(refundAmountPaise)
                        .movePointLeft(2)
                        .setScale(2);

        String refundCurrency =
                razorpayRefund.optString(
                        "currency",
                        currency
                );

        String status =
                razorpayRefund.optString(
                        "status",
                        "created"
                );

        return new GatewayRefund(
                refundId,
                paymentId,
                refundAmount,
                refundCurrency,
                status
        );

    } catch (RazorpayException e) {
        throw new IllegalStateException(
                "Unable to create refund",
                e
        );
    }
}
}