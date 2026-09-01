package com.dtrLogistic.dto.otp;

public record OtpResponse(
        String message,
        int expiresInSeconds,
        int remainingResends
) {
}