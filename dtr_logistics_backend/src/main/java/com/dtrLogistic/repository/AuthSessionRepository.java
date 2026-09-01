package com.dtrLogistic.repository;

import com.dtrLogistic.entity.AuthSession;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository
        extends JpaRepository<AuthSession, Long> {

    Optional<AuthSession>
findByTokenId(String tokenId);

    List<AuthSession>
    findByUserAndRevokedFalse(User user);

    @Modifying
    @Query("""
        UPDATE AuthSession s
        SET s.revoked = true,
            s.revokedAt = CURRENT_TIMESTAMP
        WHERE s.user = :user
          AND s.revoked = false
    """)
    int revokeAllForUser(
            @Param("user") User user
    );
}