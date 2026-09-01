
package com.dtrLogistic.service;

import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapService
        implements CommandLineRunner {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${admin.bootstrap.enabled:false}")
    private boolean enabled;

    @Value("${admin.bootstrap.email:}")
    private String email;

    @Value("${admin.bootstrap.password:}")
    private String password;

    public AdminBootstrapService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (!enabled) {
            return;
        }

        if (email == null ||
                email.isBlank() ||
                password == null ||
                password.isBlank()) {

            throw new IllegalStateException(
                    "Admin bootstrap credentials are required"
            );
        }

        if (userRepository.existsByRole(
                Role.ADMIN
        )) {

            return;
        }

        String normalizedEmail =
                email.trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(
                normalizedEmail
        )) {

            throw new IllegalStateException(
                    "Bootstrap admin email already belongs to another user"
            );
        }

        User admin = new User();

        admin.setEmail(normalizedEmail);

        admin.setPassword(
                passwordEncoder.encode(password)
        );

        admin.setRole(Role.ADMIN);

        admin.setEmailVerified(true);

        admin.setPhoneVerified(false);

        admin.setAccountEnabled(true);

        userRepository.save(admin);
    }
}