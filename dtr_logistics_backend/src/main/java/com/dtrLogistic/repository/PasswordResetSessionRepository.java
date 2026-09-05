package com.dtrLogistic.repository;

import com.dtrLogistic.entity.PasswordResetSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetSessionRepository
        extends JpaRepository<PasswordResetSession, Long> {

    Optional<PasswordResetSession> findByResetReference(String resetReference);
}
