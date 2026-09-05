package com.dtrLogistic.service;

import com.dtrLogistic.dto.payment.CreateRefundRequest;
import com.dtrLogistic.dto.payment.RefundResponse;
import com.dtrLogistic.entity.*;
import com.dtrLogistic.payment.GatewayRefund;
import com.dtrLogistic.payment.PaymentGateway;
import com.dtrLogistic.repository.PaymentRepository;
import com.dtrLogistic.repository.RefundRepository;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    public RefundService(
            RefundRepository refundRepository,
            PaymentRepository paymentRepository,
            PaymentGateway paymentGateway
    ) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public RefundResponse createRefund(
            Long paymentId,
            CreateRefundRequest request
    ) {

        if (paymentId == null) {
            throw new IllegalArgumentException("Payment ID is required");
        }

        if (request == null || request.getAmount() == null) {
            throw new IllegalArgumentException("Refund amount is required");
        }

        BigDecimal refundAmount = request.getAmount()
                .setScale(2, RoundingMode.UNNECESSARY);

        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Refund amount must be greater than zero"
            );
        }

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException(
                    "Only successful payments can be refunded"
            );
        }

        Booking booking = payment.getBooking();

if (booking.getStatus() != BookingStatus.CANCELLED) {
    throw new IllegalArgumentException(
            "Booking must be cancelled before processing this refund"
    );
}

        if (payment.getGatewayPaymentId() == null
                || payment.getGatewayPaymentId().isBlank()) {

            throw new IllegalArgumentException(
                    "Gateway payment ID is missing"
            );
        }

        BigDecimal alreadyRefunded = getRefundedAmount(payment);

        BigDecimal totalAfterRefund =
                alreadyRefunded.add(refundAmount);

        if (totalAfterRefund.compareTo(payment.getAmount()) > 0) {
            throw new IllegalArgumentException(
                    "Refund amount exceeds remaining refundable amount"
            );
        }

        boolean refundInProgress =
                refundRepository.findByPaymentOrderByCreatedAtDesc(payment)
                        .stream()
                        .anyMatch(refund ->
                                refund.getStatus() == RefundStatus.CREATED
                                        || refund.getStatus() == RefundStatus.PENDING
                        );

        if (refundInProgress) {
            throw new IllegalArgumentException(
                    "A refund is already being processed for this payment"
            );
        }

        Refund refund = new Refund();

        refund.setPayment(payment);
        refund.setBooking(payment.getBooking());
        refund.setCustomer(payment.getCustomer());
        refund.setAmount(refundAmount);
        refund.setCurrency(payment.getCurrency());
        refund.setStatus(RefundStatus.CREATED);
        refund.setReason(request.getReason());

        refund = refundRepository.save(refund);

        try {

            GatewayRefund gatewayRefund =
                    paymentGateway.createRefund(
                            payment.getGatewayPaymentId(),
                            refundAmount,
                            payment.getCurrency(),
                            "refund_" + refund.getId()
                    );

            validateGatewayRefund(
                    gatewayRefund,
                    payment,
                    refundAmount
            );

            refund.setGatewayRefundId(
                    gatewayRefund.getRefundId()
            );

            if ("processed".equalsIgnoreCase(gatewayRefund.getStatus())) {
                refund.setStatus(RefundStatus.PROCESSED);
            } else {
                refund.setStatus(RefundStatus.PENDING);
            }

            refundRepository.save(refund);

            updatePaymentRefundStatus(payment);

            return toResponse(refund);

        } catch (RuntimeException ex) {

            refund.setStatus(RefundStatus.FAILED);
            refundRepository.save(refund);

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<RefundResponse> getRefundsForPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));

        return refundRepository
                .findByPaymentOrderByCreatedAtDesc(payment)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private BigDecimal getRefundedAmount(Payment payment) {

        return refundRepository
                .findByPaymentOrderByCreatedAtDesc(payment)
                .stream()
                .filter(refund ->
                        refund.getStatus() == RefundStatus.PROCESSED
                                || refund.getStatus() == RefundStatus.PENDING
                                || refund.getStatus() == RefundStatus.CREATED
                )
                .map(Refund::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    private void validateGatewayRefund(
            GatewayRefund gatewayRefund,
            Payment payment,
            BigDecimal requestedAmount
    ) {

        if (gatewayRefund == null
                || gatewayRefund.getRefundId() == null
                || gatewayRefund.getRefundId().isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid refund response from payment gateway"
            );
        }

        if (!payment.getGatewayPaymentId()
                .equals(gatewayRefund.getPaymentId())) {

            throw new IllegalArgumentException(
                    "Refund payment ID mismatch"
            );
        }

        if (gatewayRefund.getAmount() == null
                || gatewayRefund.getAmount()
                .compareTo(requestedAmount) != 0) {

            throw new IllegalArgumentException(
                    "Refund amount mismatch"
            );
        }

        if (!payment.getCurrency()
                .equalsIgnoreCase(gatewayRefund.getCurrency())) {

            throw new IllegalArgumentException(
                    "Refund currency mismatch"
            );
        }
    }

 private void updatePaymentRefundStatus(Payment payment) {

    List<Refund> refunds =
            refundRepository
                    .findByPaymentOrderByCreatedAtDesc(payment);

    BigDecimal processedAmount =
            refunds.stream()
                    .filter(refund ->
                            refund.getStatus()
                                    == RefundStatus.PROCESSED)
                    .map(Refund::getAmount)
                    .reduce(
                            BigDecimal.ZERO,
                            BigDecimal::add
                    );

    boolean pendingRefund =
            refunds.stream()
                    .anyMatch(refund ->
                            refund.getStatus()
                                    == RefundStatus.PENDING
                                    || refund.getStatus()
                                    == RefundStatus.CREATED
                    );

    if (processedAmount.compareTo(payment.getAmount()) >= 0) {

        payment.setStatus(PaymentStatus.REFUNDED);

    } else if (pendingRefund) {

        payment.setStatus(PaymentStatus.REFUND_PENDING);

    } else {

        /*
         * Payment still has money remaining after a failed
         * or partial refund.
         */
        payment.setStatus(PaymentStatus.SUCCESS);
    }

    paymentRepository.save(payment);
}   

    private RefundResponse toResponse(Refund refund) {

        RefundResponse response = new RefundResponse();

        response.setRefundId(refund.getId());
        response.setPaymentId(refund.getPayment().getId());
        response.setBookingId(refund.getBooking().getId());
        response.setAmount(refund.getAmount());
        response.setCurrency(refund.getCurrency());
        response.setStatus(refund.getStatus());
        response.setGatewayRefundId(refund.getGatewayRefundId());
        response.setReason(refund.getReason());
        response.setCreatedAt(refund.getCreatedAt());

        return response;
    }

    @Transactional
public void processRefundWebhook(
        String rawPayload,
        String signature
) {

    if (rawPayload == null || rawPayload.isBlank()) {
        throw new IllegalArgumentException(
                "Webhook payload is required"
        );
    }

    if (signature == null || signature.isBlank()) {
        throw new IllegalArgumentException(
                "Webhook signature is required"
        );
    }

    if (!paymentGateway.verifyWebhookSignature(
            rawPayload,
            signature
    )) {
        throw new IllegalArgumentException(
                "Invalid webhook signature"
        );
    }

    JSONObject payload = new JSONObject(rawPayload);

    String event = payload.optString("event");

    switch (event) {

        case "refund.created" ->
                processRefundCreated(payload);

        case "refund.processed" ->
                processRefundProcessed(payload);

        case "refund.failed" ->
                processRefundFailed(payload);

        default -> {
            // Ignore events that this service does not process.
        }
    }
}
private void processRefundCreated(JSONObject payload) {

    JSONObject refundEntity =
            payload
                    .getJSONObject("payload")
                    .getJSONObject("refund")
                    .getJSONObject("entity");

    String gatewayRefundId =
            refundEntity.getString("id");

    String gatewayPaymentId =
            refundEntity.getString("payment_id");

    if (gatewayRefundId == null || gatewayRefundId.isBlank()) {
        throw new IllegalArgumentException(
                "Missing gateway refund ID"
        );
    }

    Refund refund = refundRepository
            .findByGatewayRefundId(gatewayRefundId)
            .orElse(null);

    /*
     * The webhook may arrive before our synchronous response
     * has stored the gateway refund ID.
     *
     * In that situation we need to locate the refund using
     * the gateway payment ID and amount.
     */
    if (refund == null) {

        BigDecimal amount =
                BigDecimal.valueOf(
                        refundEntity.getLong("amount")
                )
                .movePointLeft(2)
                .setScale(2);

        Payment payment = paymentRepository
                .findByGatewayPaymentId(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found for refund"
                        ));

        refund = refundRepository
                .findByPaymentOrderByCreatedAtDesc(payment)
                .stream()
                .filter(r ->
                        r.getGatewayRefundId() == null
                                && r.getAmount()
                                .compareTo(amount) == 0
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Refund record not found"
                        ));

        refund.setGatewayRefundId(gatewayRefundId);
    }

    if (refund.getStatus() == RefundStatus.PROCESSED) {
        return;
    }

    refund.setStatus(RefundStatus.PENDING);

    refundRepository.save(refund);

    updatePaymentRefundStatus(
            refund.getPayment()
    );
}

private void processRefundProcessed(JSONObject payload) {

    JSONObject refundEntity =
            payload
                    .getJSONObject("payload")
                    .getJSONObject("refund")
                    .getJSONObject("entity");

    String gatewayRefundId =
            refundEntity.getString("id");

    String gatewayPaymentId =
            refundEntity.getString("payment_id");

    long amountInPaise =
            refundEntity.getLong("amount");

    BigDecimal gatewayAmount =
            BigDecimal.valueOf(amountInPaise)
                    .movePointLeft(2)
                    .setScale(2);

    Refund refund = refundRepository
            .findByGatewayRefundId(gatewayRefundId)
            .orElse(null);

    if (refund == null) {

        Payment payment = paymentRepository
                .findByGatewayPaymentId(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found"
                        ));

        refund = refundRepository
                .findByPaymentOrderByCreatedAtDesc(payment)
                .stream()
                .filter(r ->
                        r.getGatewayRefundId() == null
                                && r.getAmount()
                                .compareTo(gatewayAmount) == 0
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Refund not found"
                        ));

        refund.setGatewayRefundId(gatewayRefundId);
    }

    /*
     * Idempotency:
     * processing the same webhook again does nothing.
     */
    if (refund.getStatus() == RefundStatus.PROCESSED) {
        return;
    }

    if (refund.getAmount()
            .compareTo(gatewayAmount) != 0) {

        throw new IllegalArgumentException(
                "Refund amount mismatch"
        );
    }

    if (!refund.getPayment()
            .getGatewayPaymentId()
            .equals(gatewayPaymentId)) {

        throw new IllegalArgumentException(
                "Refund payment ID mismatch"
        );
    }

    refund.setStatus(RefundStatus.PROCESSED);

    refundRepository.save(refund);

    updatePaymentRefundStatus(
            refund.getPayment()
    );
}

private void processRefundFailed(JSONObject payload) {

    JSONObject refundEntity =
            payload
                    .getJSONObject("payload")
                    .getJSONObject("refund")
                    .getJSONObject("entity");

    String gatewayRefundId =
            refundEntity.getString("id");

    Refund refund = refundRepository
            .findByGatewayRefundId(gatewayRefundId)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Refund not found"
                    ));

    /*
     * Never turn an already processed refund into FAILED.
     */
    if (refund.getStatus() == RefundStatus.PROCESSED) {
        return;
    }

    refund.setStatus(RefundStatus.FAILED);

    refundRepository.save(refund);

    updatePaymentRefundStatus(
            refund.getPayment()
    );
}
}
