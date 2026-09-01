package com.dtrLogistic.service;

import com.dtrLogistic.dto.auth.CustomerRegistrationRequest;
import com.dtrLogistic.dto.auth.CustomerRegistrationResponse;
import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.entity.VerificationPurpose;
import com.dtrLogistic.entity.VerificationSession;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationSessionService verificationSessionService;

    public CustomerService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            VerificationSessionService verificationSessionService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.verificationSessionService = verificationSessionService;
    }

    @Transactional
public CustomerRegistrationResponse register(
        CustomerRegistrationRequest request
) {

    String email =
            request.getEmail()
                    .trim()
                    .toLowerCase();

    String phone =
            request.getPhoneNumber()
                    .trim();

    if (userRepository.existsByEmailIgnoreCase(email)) {
        throw new IllegalArgumentException(
                "Email is already registered"
        );
    }

    if (userRepository.existsByPhoneNumber(phone)) {
        throw new IllegalArgumentException(
                "Phone number is already registered"
        );
    }

    User user = new User();

    user.setFirstName(
            request.getFirstName().trim()
    );

    user.setLastName(
            request.getLastName().trim()
    );

    user.setEmail(email);

    user.setPhoneNumber(phone);

    user.setPassword(
            passwordEncoder.encode(
                    request.getPassword()
            )
    );

    user.setRole(Role.CUSTOMER);

    user.setEmailVerified(false);
    user.setPhoneVerified(false);
    user.setAccountEnabled(true);

    user = userRepository.save(user);

    VerificationSession session =
        verificationSessionService.create(
                user,
                VerificationPurpose.REGISTRATION
        );
    return new CustomerRegistrationResponse(
            session.getVerificationReference(),
            "Registration successful. "
                    + "Choose Email or SMS to verify your account."
    );
}
}