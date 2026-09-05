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
            Long bookingId,
            Long quoteId,
            Long customerId,
            BigDecimal amount,
            BookingStatus status,
            LocalDateTime createdAt) {

        this.bookingId = bookingId;
        this.quoteId = quoteId;
        this.customerId = customerId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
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
}