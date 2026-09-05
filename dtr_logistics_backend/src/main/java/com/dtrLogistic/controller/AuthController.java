package com.dtrLogistic.controller;

import com.dtrLogistic.dto.auth.LoginRequest;
import com.dtrLogistic.dto.auth.LoginResponse;
import com.dtrLogistic.dto.auth.ResetPasswordRequest;
import com.dtrLogistic.service.AuthenticationService;
import com.dtrLogistic.service.ForgotPasswordService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService
            authenticationService;
    private final ForgotPasswordService forgotPasswordService;        

    public AuthController(
            AuthenticationService authenticationService, ForgotPasswordService forgotPasswordService
    ) {
        this.authenticationService =
                authenticationService;
        this.forgotPasswordService = forgotPasswordService;        
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authenticationService.login(request)
        );
    }
    @PostMapping("/reset-password")
public ResponseEntity<String> resetPassword(
        @Valid @RequestBody ResetPasswordRequest request) {

    forgotPasswordService.resetPassword(
            request.getResetReference(),
            request.getNewPassword()
    );

    return ResponseEntity.ok(
            "Password reset successfully. Please login again."
    );
}
}