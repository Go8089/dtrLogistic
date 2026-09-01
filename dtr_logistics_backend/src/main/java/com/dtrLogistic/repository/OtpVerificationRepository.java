package com.dtrLogistic.repository;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.OtpVerification;
import com.dtrLogistic.entity.VerificationSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpVerificationRepository
        extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification>
    findTopByVerificationSessionAndChannelOrderByCreatedAtDesc(
            VerificationSession session,
            OtpChannel channel
    );
}