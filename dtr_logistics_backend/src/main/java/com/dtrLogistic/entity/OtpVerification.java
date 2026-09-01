package com.dtrLogistic.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "otp_verifications",
        indexes = {
                @Index(
                        name = "idx_otp_user_purpose_channel",
                        columnList = "user_id,purpose,channel"
                )
        }
)
public class OtpVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "verification_session_id",
            nullable = false
    )
    private VerificationSession verificationSession;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpChannel channel;

    @Column(
            name = "otp_hash",
            nullable = false
    )
    private String otpHash;

    @Column(
            name = "expires_at",
            nullable = false
    )
    private LocalDateTime expiresAt;

    @Column(
            nullable = false
    )
    private int attempts = 0;

    @Column(
            name = "resend_count",
            nullable = false
    )
    private int resendCount = 0;

    @Column(
            name = "first_resend_at"
    )
    private LocalDateTime firstResendAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus status =
            VerificationStatus.PENDING;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public OtpChannel getChannel() {
        return channel;
    }

    public void setChannel(OtpChannel channel) {
        this.channel = channel;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public void setOtpHash(String otpHash) {
        this.otpHash = otpHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public int getResendCount() {
        return resendCount;
    }

    public void setResendCount(int resendCount) {
        this.resendCount = resendCount;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public VerificationStatus getStatus() {
    return status;
    }

    public void setStatus(VerificationStatus status) {
    this.status = status;
    }
    public VerificationSession getVerificationSession() {
    return verificationSession;
}

public void setVerificationSession(
        VerificationSession verificationSession
) {
    this.verificationSession =
            verificationSession;
}

public LocalDateTime getResendWindowStartedAt() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'getResendWindowStartedAt'");
}

public void setResendWindowStartedAt(LocalDateTime now) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'setResendWindowStartedAt'");
}

public Object getFirstResendAt() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'getFirstResendAt'");
}

public void setFirstResendAt(Object object) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'setFirstResendAt'");
}
}