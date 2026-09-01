package com.dtrLogistic.dto.auth;

public record CurrentUserResponse(
        Long id,
        String email,
        String role
) {
}