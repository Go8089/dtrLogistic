package com.dtrLogistic.dto.booking;

import com.dtrLogistic.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingResponse {

    private Long bookingId;

    private Long quoteId;

    private Long customerId;

    private BigDecimal amount;

    private BookingStatus status;

    private LocalDateTime createdAt;

   
    private String cancellationReason;
    private String cancelledBy;
    private Boolean refundRequired;
    private LocalDateTime cancelledAt;
    private Long paymentId;
private String paymentMethod;
private String paymentStatus;
private String gatewayPaymentId;
private LocalDateTime paidAt;

    public BookingResponse(
           
           ) {

    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getQuoteId() {
        return quoteId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }

    public void setCancelledBy(String cancelledBy) {
        this.cancelledBy = cancelledBy;
    }

    public Boolean getRefundRequired() {
        return refundRequired;
    }


    public void setRefundRequired(Boolean refundRequired) {
        this.refundRequired = refundRequired;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }


    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public void setQuoteId(Long quoteId) {
        this.quoteId = quoteId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}