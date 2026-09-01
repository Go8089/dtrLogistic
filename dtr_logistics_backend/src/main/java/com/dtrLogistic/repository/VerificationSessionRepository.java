package com.dtrLogistic.repository;

import com.dtrLogistic.entity.VerificationSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationSessionRepository
        extends JpaRepository<VerificationSession, Long> {

    Optional<VerificationSession>
    findByVerificationReference(String verificationReference);
}
