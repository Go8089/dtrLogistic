package com.dtrLogistic.controller;

import com.dtrLogistic.dto.auth.ForgotPasswordOtpRequest;
import com.dtrLogistic.dto.otp.OtpResponse;
import com.dtrLogistic.dto.otp.SendOtpRequest;
import com.dtrLogistic.dto.otp.VerifyOtpRequest;
import com.dtrLogistic.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(
            OtpService otpService
    ) {
        this.otpService = otpService;
    }

    @PostMapping("/send")
    public ResponseEntity<OtpResponse> send(
            @Valid @RequestBody
            SendOtpRequest request
    ) {

        return ResponseEntity.ok(
                otpService.sendOtp(
                        request.verificationReference(),
                        request.channel()
                )
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verify(
            @Valid @RequestBody
            VerifyOtpRequest request
    ) {

        otpService.verifyOtp(
                request.verificationReference(),
                request.channel(),
                request.otp()
        );

        return ResponseEntity.noContent()
                .build();
    }

    @PostMapping("/forgot-password/send-otp")
public ResponseEntity<OtpResponse> sendForgotPasswordOtp(
        @Valid @RequestBody ForgotPasswordOtpRequest request) {

    OtpResponse response =
            otpService.sendForgotPasswordOtp(
                    request.getResetReference(),
                    request.getChannel()
            );

    return ResponseEntity.ok(response);
}
}