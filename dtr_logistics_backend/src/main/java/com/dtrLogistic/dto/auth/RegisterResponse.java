package com.dtrLogistic.dto.auth;

public record RegisterResponse(
        Long userId,
        String verificationReference,
        String message
) {
}