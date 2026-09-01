package com.dtrLogistic.service;

import com.dtrLogistic.entity.User;
import com.dtrLogistic.entity.VerificationPurpose;
import com.dtrLogistic.entity.VerificationSession;
import com.dtrLogistic.repository.VerificationSessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class VerificationSessionService {

    private final VerificationSessionRepository repository;

    @Value("${otp.verification-session-hours:24}")
    private long sessionHours;

    public VerificationSessionService(
            VerificationSessionRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional
public VerificationSession create(
        User user,
        VerificationPurpose purpose
) {

    VerificationSession session =
            new VerificationSession();

    session.setUser(user);
    session.setPurpose(purpose);

    session.setExpiresAt(
            LocalDateTime.now()
                    .plusHours(sessionHours)
    );

    return repository.save(session);
}

    public VerificationSession getValidSession(
        String reference,
        VerificationPurpose expectedPurpose
) {

    VerificationSession session =
            repository
                    .findByVerificationReference(reference)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Invalid verification reference"
                            )
                    );

    if (session.getPurpose() != expectedPurpose) {
        throw new IllegalArgumentException(
                "Invalid verification purpose"
        );
    }

    if (!LocalDateTime.now()
            .isBefore(session.getExpiresAt())) {

        throw new IllegalArgumentException(
                "Verification session has expired"
        );
    }

    return session;
}

@Transactional
public String createRegistrationSession(
        User user
) {

    VerificationSession session =
            new VerificationSession();

    session.setUser(user);

    session.setPurpose(
            VerificationPurpose.REGISTRATION
    );

    session.setExpiresAt(
            LocalDateTime.now()
                    .plusHours(24)
    );

    session.setVerificationReference(
            UUID.randomUUID()
                    .toString()
    );

    repository.save(
            session
    );

    return session.getVerificationReference();
}
}