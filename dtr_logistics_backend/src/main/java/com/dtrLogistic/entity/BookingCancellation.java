package com.dtrLogistic.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "booking_cancellations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_booking_cancellation_booking",
            columnNames = "booking_id"
        )
    }
)
public class BookingCancellation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cancelled_by_user_id", nullable = false)
    private User cancelledByUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancelled_by", nullable = false, length = 20)
    private CancelledBy cancelledBy;

    @Column(length = 500)
    private String reason;

    @Column(name = "refund_required", nullable = false)
    private boolean refundRequired;

    @Column(nullable = false)
    private LocalDateTime cancelledAt;

    @PrePersist
    protected void onCreate() {
        if (cancelledAt == null) {
            cancelledAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public User getCancelledByUser() {
        return cancelledByUser;
    }

    public void setCancelledByUser(User cancelledByUser) {
        this.cancelledByUser = cancelledByUser;
    }

    public CancelledBy getCancelledBy() {
        return cancelledBy;
    }

    public void setCancelledBy(CancelledBy cancelledBy) {
        this.cancelledBy = cancelledBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isRefundRequired() {
        return refundRequired;
    }

    public void setRefundRequired(boolean refundRequired) {
        this.refundRequired = refundRequired;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }
}