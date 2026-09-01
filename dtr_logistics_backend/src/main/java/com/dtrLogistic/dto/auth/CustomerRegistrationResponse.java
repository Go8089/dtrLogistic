package com.dtrLogistic.dto.auth;

public record CustomerRegistrationResponse(
        String verificationReference,
        String message
) {
}