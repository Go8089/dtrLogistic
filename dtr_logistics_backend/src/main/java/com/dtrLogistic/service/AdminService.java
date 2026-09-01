package com.dtrLogistic.service;

import com.dtrLogistic.dto.admin.AdminResponse;
import com.dtrLogistic.dto.admin.CreateAdminRequest;
import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AdminResponse createAdmin(
            CreateAdminRequest request
    ) {

        String email =
                request.email()
                        .trim()
                        .toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(
                email
        )) {

            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User admin = new User();

        admin.setEmail(email);

        admin.setPassword(
                passwordEncoder.encode(
                        request.password()
                )
        );

        admin.setRole(Role.ADMIN);

        admin.setEmailVerified(true);

        admin.setPhoneVerified(false);

        admin.setAccountEnabled(true);

        admin = userRepository.save(admin);

        return new AdminResponse(
                admin.getId(),
                admin.getEmail(),
                admin.getRole().name()
        );
    }
}