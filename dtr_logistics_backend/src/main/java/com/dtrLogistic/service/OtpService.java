package com.dtrLogistic.service;

import com.dtrLogistic.dto.otp.OtpResponse;
import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.OtpPurpose;
import com.dtrLogistic.entity.OtpVerification;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.entity.VerificationPurpose;
import com.dtrLogistic.entity.VerificationSession;
import com.dtrLogistic.repository.OtpVerificationRepository;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpDeliveryService deliveryService;
    private final VerificationSessionService verificationSessionService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${otp.expiration-seconds:60}")
    private long expirationSeconds;

    @Value("${otp.max-resends:3}")
    private int maxResends;

    @Value("${otp.resend-window-minutes:30}")
    private long resendWindowMinutes;

    @Value("${otp.max-attempts:5}")
    private int maxAttempts;

    @Value("${otp.length:6}")
    private int otpLength;

    public OtpService(
            OtpVerificationRepository otpRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OtpDeliveryService deliveryService,
            VerificationSessionService verificationSessionService
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.deliveryService = deliveryService;
        this.verificationSessionService = verificationSessionService;
    }

    @Transactional
public OtpResponse sendOtp(
        String verificationReference,
        OtpChannel channel  
) {
    VerificationSession session =
        verificationSessionService.getValidSession(
                verificationReference,
                VerificationPurpose.REGISTRATION
        );

User user = session.getUser();

OtpVerification verification =
        otpRepository
                .findTopByVerificationSessionAndChannelOrderByCreatedAtDesc(
                        session,
                        channel
                )
                .orElseGet(() -> {

                    OtpVerification newOtp =
                            new OtpVerification();

                    newOtp.setVerificationSession(
                            session
                    );

                    newOtp.setChannel(channel);

                    return newOtp;
                });

  String otp = generateOtp();

verification.setOtpHash(
        passwordEncoder.encode(otp)
);

verification.setExpiresAt(
        LocalDateTime.now()
                .plusSeconds(expirationSeconds)
);

verification.setAttempts(0);

verification.setStatus(
        VerificationStatus.PENDING
);

otpRepository.save(verification);
deliveryService.sendOtp(
        user,
        channel,
        otp
);

}

    @Transactional
public OtpResponse verifyOtp(
        String verificationReference,
        OtpChannel channel,
        String otp
) {

    VerificationSession session =
        verificationSessionService.getValidSession(
                verificationReference,
                VerificationPurpose.REGISTRATION
        );

        OtpVerification verification =
        otpRepository
                .findTopByVerificationSessionAndChannelOrderByCreatedAtDesc(
                        session,
                        channel
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No OTP has been sent"
                        )
                );


    if (verification.getChannel() != channel) {
        throw new IllegalArgumentException(
                "Invalid OTP channel"
        );
    }

    if (verification.getStatus()
            == com.dtrLogistic.entity.VerificationStatus.VERIFIED) {

        throw new IllegalArgumentException(
                "OTP has already been verified"
        );
    }

    LocalDateTime now = LocalDateTime.now();

    if (!now.isBefore(verification.getExpiresAt())) {

        verification.setStatus(
                com.dtrLogistic.entity.VerificationStatus.EXPIRED
        );

        otpRepository.save(verification);

        throw new IllegalArgumentException(
                "OTP has expired"
        );
    }

    if (verification.getAttempts() >= maxAttempts) {
        throw new IllegalArgumentException(
                "Maximum OTP verification attempts exceeded"
        );
    }

    boolean valid =
            passwordEncoder.matches(
                    otp,
                    verification.getOtpHash()
            );

    if (!valid) {

        verification.setAttempts(
                verification.getAttempts() + 1
        );

        otpRepository.save(verification);

        int remainingAttempts =
                maxAttempts -
                        verification.getAttempts();

        throw new IllegalArgumentException(
                "Invalid OTP. Remaining attempts: "
                        + remainingAttempts
        );
    }

    verification.setVerifiedAt(now);

    verification.setStatus(
            com.dtrLogistic.entity.VerificationStatus.VERIFIED
    );

    otpRepository.save(verification);
    User user = session.getUser();
    markUserVerified(
            user,
            channel
    );

    return new OtpResponse(
            true,
            "OTP verified successfully",
            verification.getVerificationReference(),
            0,
            0
    );
}

    private String generateOtp() {

        int minimum = (int) Math.pow(10, otpLength - 1);
        int maximum = (int) Math.pow(10, otpLength);

        int value =
                secureRandom.nextInt(
                        maximum - minimum
                ) + minimum;

        return String.valueOf(value);
    }

    private void checkResendLimit(
            OtpVerification verification,
            LocalDateTime now
    ) {

        LocalDateTime windowStart =
                verification.getResendWindowStartedAt();

        if (windowStart == null) {

            verification.setResendWindowStartedAt(now);
            verification.setResendCount(0);

            return;
        }

        long minutes =
                ChronoUnit.MINUTES.between(
                        windowStart,
                        now
                );

        if (minutes >= resendWindowMinutes) {

            /*
             * Start a new 30-minute window.
             */
            verification.setResendWindowStartedAt(now);
            verification.setResendCount(0);

            return;
        }

        if (verification.getResendCount() >= maxResends) {

            long remainingMinutes =
                    resendWindowMinutes - minutes;

            throw new IllegalArgumentException(
                    "OTP resend limit reached. "
                            + "Try again in approximately "
                            + remainingMinutes
                            + " minutes."
            );
        }
    }

    private void validateChannel(
            User user,
            OtpChannel channel,
            OtpPurpose purpose
    ) {

        if (purpose == OtpPurpose.REGISTRATION) {

            if (user.isEmailVerified()
                    && channel == OtpChannel.EMAIL) {

                throw new IllegalArgumentException(
                        "Email is already verified"
                );
            }

            if (user.isPhoneVerified()
                    && channel == OtpChannel.SMS) {

                throw new IllegalArgumentException(
                        "Phone is already verified"
                );
            }
        }

        if (channel == OtpChannel.EMAIL
                && (user.getEmail() == null
                || user.getEmail().isBlank())) {

            throw new IllegalArgumentException(
                    "User does not have an email address"
            );
        }

        if (channel == OtpChannel.SMS
                && (user.getPhoneNumber() == null
                || user.getPhoneNumber().isBlank())) {

            throw new IllegalArgumentException(
                    "User does not have a phone number"
            );
        }
    }

    private void markUserVerified(
            User user,
            OtpChannel channel,
            OtpPurpose purpose
    ) {

        if (purpose == OtpPurpose.REGISTRATION) {

            if (channel == OtpChannel.EMAIL) {
                user.setEmailVerified(true);
            }

            if (channel == OtpChannel.SMS) {
                user.setPhoneVerified(true);
            }

            userRepository.save(user);
        }
    }
}