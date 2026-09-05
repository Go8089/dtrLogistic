package com.dtrLogistic.service;

import com.dtrLogistic.dto.auth.LoginRequest;
import com.dtrLogistic.dto.auth.LoginResponse;
import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.exception.AccountNotVerifiedException;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private static final long
            TOKEN_EXPIRATION_SECONDS =
            72L * 60L * 60L;

    private final AuthenticationManager
            authenticationManager;

    private final UserRepository userRepository;

    private final JwtService jwtService;
    private final AuthSessionService authSessionService;
    public AuthenticationService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService,
            AuthSessionService authSessionService
    ) {
        this.authenticationManager =
                authenticationManager;

        this.userRepository =
                userRepository;

        this.jwtService =
                jwtService;

        this.authSessionService =
            authSessionService;        
    }

    public LoginResponse login(
            LoginRequest request
    ) {

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        User user =
                userRepository
                        .findByEmailIgnoreCase(email)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid email or password"
                                )
                        );

                        if (user.getRole() == Role.CUSTOMER
        && !user.isAccountEnabled()) {

    throw new BadCredentialsException(
            "Account verification is required"
    );
}

         if (!user.isEmailVerified()
         && !user.isPhoneVerified()) {

            throw new AccountNotVerifiedException(
            "Account verification is required");}                

        AuthSessionService.CreatedSession
        createdSession =
        authSessionService.create(user);

        String token =
        jwtService.generateToken(
                user,
                createdSession.session().getId()
        );

        return new LoginResponse(
        token,
        createdSession.refreshToken(),
        "Bearer",
        TOKEN_EXPIRATION_SECONDS
);
    }
}