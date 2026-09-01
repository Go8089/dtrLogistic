package com.dtrLogistic.dto.otp;

import com.dtrLogistic.entity.OtpChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record VerifyOtpRequest(

        @NotBlank
        String verificationReference,

        @NotNull
        OtpChannel channel,

        @NotBlank
        @Pattern(
                regexp = "\\d{6}",
                message = "OTP must contain 6 digits"
        )
        String otp

) {
}