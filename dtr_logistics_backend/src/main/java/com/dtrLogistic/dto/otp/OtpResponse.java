package com.dtrLogistic.dto.otp;

public record OtpResponse(
        boolean success,
        String message,
        String verificationReference,
        long expiresInSeconds,
        int remainingResends
) {
}