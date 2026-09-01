package com.dtrLogistic.controller;

import com.dtrLogistic.dto.auth.LoginResponse;
import com.dtrLogistic.dto.auth.RefreshTokenRequest;
import com.dtrLogistic.entity.AuthSession;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.AuthSessionRepository;
import com.dtrLogistic.security.JwtService;
import com.dtrLogistic.security.RefreshTokenService;
import com.dtrLogistic.service.AuthSessionService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class RefreshTokenController {

    private final AuthSessionRepository sessionRepository;

    private final RefreshTokenService refreshTokenService;
    private final AuthSessionService authSessionService;
    private final JwtService jwtService;

    public RefreshTokenController(
            AuthSessionRepository sessionRepository,
            RefreshTokenService refreshTokenService,
            JwtService jwtService,
            AuthSessionService authSessionService
    ) {
        this.sessionRepository =
                sessionRepository;

        this.refreshTokenService =
                refreshTokenService;

        this.jwtService = jwtService;

        this.authSessionService = authSessionService;
    }

    @PostMapping("/refresh")
public ResponseEntity<LoginResponse> refresh(
        @Valid @RequestBody
        RefreshTokenRequest request
) {
     String refreshToken =
        request.refreshToken();

String[] parts =
        refreshToken.split("\\.", 2);

if (parts.length != 2) {

    throw new IllegalArgumentException(
            "Invalid refresh token"
    );
}

String tokenId = parts[0];

String secret = parts[1];
    AuthSession oldSession =
             sessionRepository
                .findByTokenId(tokenId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid refresh token"
                        )
                );

                if (!refreshTokenService.matches(
        secret,
        oldSession.getRefreshTokenHash()
)) {

    throw new IllegalArgumentException(
            "Invalid refresh token"
    );
}

    if (oldSession.isRevoked()) {

    authSessionService.revokeAll(
            oldSession.getUser()
    );

    throw new IllegalArgumentException(
            "Refresh token reuse detected"
    );
}

    if (!LocalDateTime.now()
            .isBefore(oldSession.getExpiresAt())) {

        throw new IllegalArgumentException(
                "Refresh token has expired"
        );
    }

    if (!refreshTokenService.matches(
            request.refreshToken(),
            oldSession.getRefreshTokenHash()
    )) {

        throw new IllegalArgumentException(
                "Invalid refresh token"
        );
    }

    AuthSessionService.CreatedSession
            newSession =
            authSessionService.rotate(
                    oldSession
            );

    String accessToken =
            jwtService.generateToken(
                    newSession.session().getUser(),
                    newSession.session().getId()
            );

    return ResponseEntity.ok(
            new LoginResponse(
                    accessToken,
                    newSession.refreshToken(),
                    "Bearer",
                    72L * 60L * 60L
            )
    );
}
}