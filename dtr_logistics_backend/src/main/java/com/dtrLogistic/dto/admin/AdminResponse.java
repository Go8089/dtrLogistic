package com.dtrLogistic.dto.admin;

public record AdminResponse(
        Long id,
        String email,
        String role
) {
}