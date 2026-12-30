package com.dtrLogistic.service;

import com.dtrLogistic.config.OtpProperties;
import com.dtrLogistic.dto.otp.OtpResponse;
import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.OtpPurpose;
import com.dtrLogistic.entity.OtpVerification;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.entity.VerificationPurpose;
import com.dtrLogistic.entity.VerificationSession;
import com.dtrLogistic.entity.VerificationStatus;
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
    private final OtpProperties otpProperties;
    private final ForgotPasswordService forgotPasswordService;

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
            VerificationSessionService verificationSessionService,
            OtpProperties otpProperties,
            ForgotPasswordService forgotPasswordService
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.deliveryService = deliveryService;
        this.verificationSessionService = verificationSessionService;
        this.otpProperties = otpProperties;
        this.forgotPasswordService = forgotPasswordService;
    }

@Transactional
public OtpResponse sendOtp(
        String verificationReference,
        OtpChannel channel
) {

    VerificationSession session =
            verificationSessionService
                    .getValidSession(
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
                    .orElse(null);

    if (verification == null) {

        verification =
                new OtpVerification();

        verification.setVerificationSession(
                session
        );

        verification.setChannel(channel);

        verification.setResendCount(0);
    } else {

        validateResendLimit(
                verification
        );
    }

    String otp =
            generateOtp();

    verification.setOtpHash(
            passwordEncoder.encode(otp)
    );

    verification.setExpiresAt(
            LocalDateTime.now()
                    .plusSeconds(
                            otpProperties
                                    .getExpirationSeconds()
                    )
    );

    verification.setAttempts(0);

    verification.setStatus(
            VerificationStatus.PENDING
    );

    if (verification.getFirstResendAt() == null) {

        verification.setFirstResendAt(
                LocalDateTime.now()
        );

    } else {

        verification.setResendCount(
                verification.getResendCount() + 1
        );
    }
try {

    deliveryService.sendOtp(
            user,
            channel,
            otp
    );

} catch (Exception exception) {

    // Do not leave the OTP as a usable "sent" state.
    verification.setStatus(
            VerificationStatus.REVOKED
    );
}
    otpRepository.save(verification);

     throw new IllegalStateException(
            "Unable to deliver OTP. Please try again."
    );
}    
@Transactional
public void verifyOtp(
        String verificationReference,
        OtpChannel channel,
        String otp
) {

    VerificationSession session =
            verificationSessionService
                    .getValidSession(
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
                                    "OTP has not been sent"
                            )
                    );

    if (verification.getStatus()
            != VerificationStatus.PENDING) {

        throw new IllegalStateException(
                "OTP is no longer valid"
        );
    }

    if (!LocalDateTime.now()
            .isBefore(verification.getExpiresAt())) {

        verification.setStatus(
                VerificationStatus.EXPIRED
        );

        otpRepository.save(verification);

        throw new IllegalStateException(
                "OTP has expired"
        );
    }

    if (verification.getAttempts()
            >= otpProperties.getMaxAttempts()) {

        verification.setStatus(
                VerificationStatus.MAX_ATTEMPTS_EXCEEDED
        );

        otpRepository.save(verification);

        throw new IllegalStateException(
                "Maximum OTP attempts exceeded"
        );
    }

    boolean matches =
            passwordEncoder.matches(
                    otp,
                    verification.getOtpHash()
            );

    if (!matches) {

        verification.setAttempts(
                verification.getAttempts() + 1
        );

        if (verification.getAttempts()
                >= otpProperties.getMaxAttempts()) {

            verification.setStatus(
                    VerificationStatus
                            .MAX_ATTEMPTS_EXCEEDED
            );
        }

        otpRepository.save(verification);

        throw new IllegalArgumentException(
                "Invalid OTP"
        );
    }

    verification.setStatus(
            VerificationStatus.VERIFIED
    );

    verification.setVerifiedAt(
            LocalDateTime.now()
    );

    otpRepository.save(verification);

    markUserChannelVerified(
            session.getUser(),
            channel
    );
}   
 private void activateIfFullyVerified( User user) {

    if (user.isEmailVerified()
            || user.isPhoneVerified()) {

        user.setAccountEnabled(true);

        userRepository.save(user);
    }
}
    private String generateOtp() {

    int max =
            (int) Math.pow(
                    10,
                    otpProperties.getLength()
            );

    int otp =
            secureRandom.nextInt(
                    max
            );

    return String.format(
            "%0" +
                    otpProperties.getLength()
                    + "d",
            otp
    );
}

    private void checkResendLimit(
            OtpVerification verification,
            LocalDateTime now
    ) {

        LocalDateTime windowStart =
                verification.getFirstResendAt();

        if (windowStart == null) {

            verification.setFirstResendAt(now);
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
            verification.setFirstResendAt(now);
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

    private void markUserChannelVerified(
        User user,
        OtpChannel channel
) {

    if (channel == OtpChannel.EMAIL) {

        user.setEmailVerified(true);

    } else if (channel == OtpChannel.SMS) {

        user.setPhoneVerified(true);
    }

    userRepository.save(user);
}

    private void validateResendLimit(
        OtpVerification verification
) {

    LocalDateTime now =
            LocalDateTime.now();

    if (verification.getFirstResendAt() == null) {
        return;
    }

    LocalDateTime windowEnd =
            verification.getFirstResendAt()
                    .plusMinutes(
                            otpProperties
                                    .getResendWindowMinutes()
                    );

    if (now.isAfter(windowEnd)) {

        verification.setResendCount(0);

        verification.setFirstResendAt(null);

        return;
    }

    if (verification.getResendCount()
            >= otpProperties.getMaxResends()) {

        throw new IllegalStateException(
                "OTP resend limit reached. Please try again later."
        );
    }
}

@Transactional
public OtpResponse sendForgotPasswordOtp(
        String resetReference,
        OtpChannel channel) {

    User user = forgotPasswordService
            .getCustomerForReset(resetReference);

    // Reuse your existing OTP generation logic
   

    // Reuse your existing BCrypt hashing
    
 VerificationSession session =
            verificationSessionService
                    .getValidSession(
                            resetReference,
                            VerificationPurpose.REGISTRATION
                    );

     user = session.getUser();

    OtpVerification verification =
            otpRepository
                    .findTopByVerificationSessionAndChannelOrderByCreatedAtDesc(
                            session,
                            channel
                    )
                    .orElse(null);

    if (verification == null) {

        verification =
                new OtpVerification();

        verification.setVerificationSession(
                session
        );

        verification.setChannel(channel);

        verification.setResendCount(0);
    } else {

        validateResendLimit(
                verification
        );
    }

    String otp =
            generateOtp();

    verification.setOtpHash(
            passwordEncoder.encode(otp)
    );

    verification.setExpiresAt(
            LocalDateTime.now()
                    .plusSeconds(
                            otpProperties
                                    .getExpirationSeconds()
                    )
    );

    verification.setAttempts(0);

    verification.setStatus(
            VerificationStatus.PENDING
    );

    if (verification.getFirstResendAt() == null) {

        verification.setFirstResendAt(
                LocalDateTime.now()
        );

    } else {

        verification.setResendCount(
                verification.getResendCount() + 1
        );
    }
try {

    deliveryService.sendOtp(
            user,
            channel,
            otp
    );

} catch (Exception exception) {

    // Do not leave the OTP as a usable "sent" state.
    verification.setStatus(
            VerificationStatus.REVOKED
    );
}
    otpRepository.save(verification);

     throw new IllegalStateException(
            "Unable to deliver OTP. Please try again."
    );
}    

@Transactional
public void verifyForgotPasswordOtp(
        String resetReference,
        OtpChannel channel,
        String otp) {

    User user = forgotPasswordService
            .getCustomerForReset(resetReference);

    OtpVerification verification =
            otpRepository
                    .findTopByVerificationSessionAndChannelOrderByCreatedAtDesc(
                            resetReference,
                            channel
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "OTP not found"
                            ));

    if (!verification.getUser().getId().equals(user.getId())) {
        throw new IllegalArgumentException("Invalid OTP");
    }

    if (verification.getStatus() != VerificationStatus.PENDING) {
        throw new IllegalArgumentException("OTP is no longer valid");
    }

    if (verification.getExpiresAt()
            .isBefore(LocalDateTime.now())) {

        verification.setStatus(VerificationStatus.EXPIRED);
        otpRepository.save(verification);

        throw new IllegalArgumentException("OTP expired");
    }

    if (verification.getAttempts()
            >= otpProperties.getMaxAttempts()) {

        verification.setStatus(
                VerificationStatus.MAX_ATTEMPTS_EXCEEDED
        );

        otpRepository.save(verification);

        throw new IllegalArgumentException(
                "Maximum OTP attempts exceeded"
        );
    }

    verification.setAttempts(
            verification.getAttempts() + 1
    );

    if (!passwordEncoder.matches(
            otp,
            verification.getOtpHash())) {

        otpRepository.save(verification);

        throw new IllegalArgumentException(
                "Invalid OTP"
        );
    }

    verification.setStatus(
            VerificationStatus.VERIFIED
    );

    verification.setVerifiedAt(
            LocalDateTime.now()
    );

    otpRepository.save(verification);

    // Mark password-reset session as verified
    forgotPasswordService.markOtpVerified(
            resetReference
    );
}
}