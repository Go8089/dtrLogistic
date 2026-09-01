package com.dtrLogistic.controller;

import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.security.JwtService;
import com.dtrLogistic.service.AuthSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class LogoutController {

    private final JwtService jwtService;

    private final AuthSessionService
            authSessionService;

    public LogoutController(
            JwtService jwtService,
            AuthSessionService authSessionService
    ) {
        this.jwtService = jwtService;
        this.authSessionService =
                authSessionService;
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request
    ) {

        String token =
                extractToken(request);

        Long sessionId =
                jwtService.extractSessionId(token);

        authSessionService.revoke(sessionId);

        return ResponseEntity.noContent()
                .build();
    }

    private String extractToken(
            HttpServletRequest request
    ) {

        String header =
                request.getHeader("Authorization");

        if (header == null ||
                !header.startsWith("Bearer ")) {

            throw new IllegalArgumentException(
                    "Bearer token is required"
            );
        }

        return header.substring(7);
    }

    @PostMapping("/logout-all")
public ResponseEntity<Void> logoutAll(
        Authentication authentication,
        UserRepository userRepository
) {

    String email =
            authentication.getName();

    User user =
            userRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow();

    authSessionService.revokeAll(user);

    return ResponseEntity.noContent()
            .build();
}
}