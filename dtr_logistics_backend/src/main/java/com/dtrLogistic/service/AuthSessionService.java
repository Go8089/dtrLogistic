package com.dtrLogistic.service;

import com.dtrLogistic.entity.AuthSession;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.AuthSessionRepository;
import com.dtrLogistic.security.RefreshTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthSessionService {

    private final AuthSessionRepository repository;

    private final RefreshTokenService refreshTokenService;

    @Value("${jwt.refresh-expiration-ms:2592000000}")
    private long refreshExpirationMs;

    public AuthSessionService(
            AuthSessionRepository repository,
            RefreshTokenService refreshTokenService
    ) {
        this.repository = repository;
        this.refreshTokenService =
                refreshTokenService;
    }

    @Transactional
public CreatedSession create(User user) {

    String tokenId =
            refreshTokenService.generateTokenId();

    String secret =
            refreshTokenService.generateSecret();

    AuthSession session =
            new AuthSession();

    session.setUser(user);

    session.setTokenId(tokenId);

    session.setRefreshTokenHash(
            refreshTokenService.hash(secret)
    );

    session.setExpiresAt(
            LocalDateTime.now()
                    .plusNanos(
                            refreshExpirationMs
                                    * 1_000_000
                    )
    );

    session = repository.save(session);

    String refreshToken =
            tokenId + "." + secret;

    return new CreatedSession(
            session,
            refreshToken
    );
}

    @Transactional(readOnly = true)
    public AuthSession getActiveSession(
            Long sessionId
    ) {

        AuthSession session =
                repository.findById(sessionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Authentication session not found"
                                )
                        );

        if (session.isRevoked()) {
            throw new IllegalArgumentException(
                    "Authentication session has been revoked"
            );
        }

        if (!LocalDateTime.now()
                .isBefore(session.getExpiresAt())) {

            throw new IllegalArgumentException(
                    "Authentication session has expired"
            );
        }

        return session;
    }

    @Transactional
    public void revoke(
            Long sessionId
    ) {

        AuthSession session =
                repository.findById(sessionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Authentication session not found"
                                )
                        );

        if (!session.isRevoked()) {

            session.setRevoked(true);

            session.setRevokedAt(
                    LocalDateTime.now()
            );

            repository.save(session);
        }
    }

    @Transactional
    public void revokeAll(User user) {

        repository.revokeAllForUser(user);
    }

    public record CreatedSession(
            AuthSession session,
            String refreshToken
    ) {
    }

    @Transactional
public CreatedSession rotate(
        AuthSession oldSession
) {

    if (oldSession.isRevoked()) {
        throw new IllegalArgumentException(
                "Authentication session has been revoked"
        );
    }

    if (!LocalDateTime.now()
            .isBefore(oldSession.getExpiresAt())) {

        throw new IllegalArgumentException(
                "Authentication session has expired"
        );
    }

    // Revoke old session
    oldSession.setRevoked(true);
    oldSession.setRevokedAt(
            LocalDateTime.now()
    );

    repository.save(oldSession);

    // Create a completely new session
    return create(oldSession.getUser());
}
}