package com.dtrLogistic.controller;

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

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/send")
    public ResponseEntity<OtpResponse> sendOtp(
            @Valid @RequestBody SendOtpRequest request
    ) {

        return ResponseEntity.ok(
                otpService.sendOtp(
                        request.getVerificationReference(),
                        request.getChannel()
                )
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<OtpResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {

        return ResponseEntity.ok(
                otpService.verifyOtp(
                        request.getVerificationReference(),
                        request.getChannel(),
                        request.getOtp()
                )
        );
    }
}