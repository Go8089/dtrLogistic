package com.dtrLogistic.dto.payment;

import com.dtrLogistic.entity.RefundStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RefundResponse {

    private Long refundId;
    private Long paymentId;
    private Long bookingId;
    private BigDecimal amount;
    private String currency;
    private RefundStatus status;
    private String gatewayRefundId;
    private String reason;
    private LocalDateTime createdAt;

    // Generate getters/setters
    public void setRefundId(Long refundId) {
    this.refundId = refundId;
}

public void setPaymentId(Long paymentId) {
    this.paymentId = paymentId;
}

public void setBookingId(Long bookingId) {
    this.bookingId = bookingId;
}

public void setAmount(BigDecimal amount) {
    this.amount = amount;
}

public void setCurrency(String currency) {
    this.currency = currency;
}

public void setStatus(RefundStatus status) {
    this.status = status;
}

public void setGatewayRefundId(String gatewayRefundId) {
    this.gatewayRefundId = gatewayRefundId;
}

public void setReason(String reason) {
    this.reason = reason;
}

public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
}
}
