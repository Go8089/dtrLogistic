
package com.dtrLogistic.service;

import com.dtrLogistic.dto.auth.RegisterRequest;
import com.dtrLogistic.dto.auth.RegisterResponse;
import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.util.PhoneNumberUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final VerificationSessionService
            verificationSessionService;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            VerificationSessionService verificationSessionService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.verificationSessionService =
                verificationSessionService;
    }

    @Transactional
    public RegisterResponse register(
            RegisterRequest request
    ) {

        String email =
                request.email()
                        .trim()
                        .toLowerCase();

        String phone =
                PhoneNumberUtil.normalizeIndia(
                        request.phoneNumber()
                );

        if (userRepository.existsByEmailIgnoreCase(
                email
        )) {

            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(
                        request.password()
                )
        );

        user.setPhoneNumber(phone);

        user.setRole(Role.CUSTOMER);

        user.setEmailVerified(false);

        user.setPhoneVerified(false);

        user.setAccountEnabled(false);

        user = userRepository.save(user);

        String reference =
                verificationSessionService
                        .createRegistrationSession(
                                user
                        );

        return new RegisterResponse(
                user.getId(),
                reference,
                "Registration created. Choose email or SMS verification."
        );
    }
}