package com.dtrLogistic.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "verification_sessions",
        indexes = {
                @Index(
                        name = "idx_verification_reference",
                        columnList = "verification_reference"
                )
        }
)
public class VerificationSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @Column(
            name = "verification_reference",
            nullable = false,
            unique = true,
            length = 64
    )
    private String verificationReference;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private VerificationPurpose purpose;

    @Column(
            name = "expires_at",
            nullable = false
    )
    private LocalDateTime expiresAt;

    @Column(
            name = "created_at",
            nullable = false
    )
    private LocalDateTime createdAt;

    public VerificationSession() {
    }

    @PrePersist
    protected void onCreate() {

        createdAt = LocalDateTime.now();

        if (verificationReference == null) {
            verificationReference =
                    UUID.randomUUID()
                            .toString()
                            .replace("-", "");
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getVerificationReference() {
        return verificationReference;
    }

    public void setVerificationReference(
            String verificationReference
    ) {
        this.verificationReference =
                verificationReference;
    }

    public VerificationPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(
            VerificationPurpose purpose
    ) {
        this.purpose = purpose;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(
            LocalDateTime expiresAt
    ) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}