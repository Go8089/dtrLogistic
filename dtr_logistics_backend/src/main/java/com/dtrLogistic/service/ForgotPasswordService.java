package com.dtrLogistic.service;

import com.dtrLogistic.dto.auth.ForgotPasswordResponse;
import com.dtrLogistic.entity.PasswordResetSession;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.PasswordResetSessionRepository;
import com.dtrLogistic.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ForgotPasswordService {

    private final UserRepository userRepository;
    private final PasswordResetSessionRepository resetSessionRepository;
     private final PasswordEncoder passwordEncoder;
     private final AuthSessionService authSessionService;
    public ForgotPasswordService(
            UserRepository userRepository,
            PasswordResetSessionRepository resetSessionRepository, PasswordEncoder passwordEncoder, AuthSessionService authSessionService) {

        this.userRepository = userRepository;
        this.resetSessionRepository = resetSessionRepository;
        this.authSessionService = authSessionService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ForgotPasswordResponse startReset(String identifier) {

        String value = identifier.trim();

        User user;

        if (value.contains("@")) {

            String email = value.toLowerCase();

            user = userRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Customer not found"
                            ));

        } else {

            String phone = normalizeIndiaPhone(value);

            user = userRepository
                    .findByPhone(phone)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Customer not found"
                            ));
        }

        // Only CUSTOMER can use customer forgot-password flow
        if (user.getRole() == null ||
                !user.getRole().name().equals("CUSTOMER")) {

            throw new IllegalArgumentException(
                    "Customer not found"
            );
        }

        String resetReference = UUID.randomUUID().toString();

        PasswordResetSession session =
                new PasswordResetSession();

        session.setUser(user);
        session.setResetReference(resetReference);

        // Reset session valid for 10 minutes
        session.setCreatedAt(LocalDateTime.now());
        session.setExpiresAt(
                LocalDateTime.now().plusMinutes(10)
        );

        session.setCompleted(false);

        resetSessionRepository.save(session);

        return new ForgotPasswordResponse(
                resetReference,
                "Customer verified. Please choose EMAIL or SMS for OTP."
        );
    }

    private String normalizeIndiaPhone(String phone) {

        phone = phone.replaceAll("[\\s-]", "");

        if (phone.startsWith("+91")) {
            return phone;
        }

        if (phone.startsWith("91") && phone.length() == 12) {
            return "+" + phone;
        }

        if (phone.length() == 10) {
            return "+91" + phone;
        }

        throw new IllegalArgumentException(
                "Invalid Indian mobile number"
        );
    }
    @Transactional
public User getCustomerForReset(String resetReference) {

    PasswordResetSession session =
            resetSessionRepository
                    .findByResetReference(resetReference)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Invalid reset reference"
                            ));

    if (session.isCompleted()) {
        throw new IllegalArgumentException(
                "Password reset already completed"
        );
    }

    if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
        throw new IllegalArgumentException(
                "Password reset session expired"
        );
    }

    User user = session.getUser();

    if (user.getRole() == null ||
            !user.getRole().name().equals("CUSTOMER")) {
        throw new IllegalArgumentException(
                "Customer not found"
        );
    }

    return user;
}

@Transactional
public void resetPassword(
        String resetReference,
        String newPassword) {

    PasswordResetSession session =
            resetSessionRepository
                    .findByResetReference(resetReference)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Invalid reset reference"
                            ));

    if (session.isCompleted()) {
        throw new IllegalArgumentException(
                "Password reset already completed"
        );
    }

    if (!session.isOtpVerified()) {
        throw new IllegalArgumentException(
                "OTP verification required"
        );
    }

    if (session.getExpiresAt()
            .isBefore(LocalDateTime.now())) {

        throw new IllegalArgumentException(
                "Password reset session expired"
        );
    }

    User user = session.getUser();

    // Hash the new password
    user.setPassword(
            passwordEncoder.encode(newPassword)
    );

    userRepository.save(user);

    // Immediately invalidate all existing sessions
    authSessionService.revokeAll(user);

    // Prevent this reset reference from being reused
    session.setCompleted(true);

    resetSessionRepository.save(session);
}
}
