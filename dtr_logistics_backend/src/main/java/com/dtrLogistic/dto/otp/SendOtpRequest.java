package com.dtrLogistic.dto.otp;

import com.dtrLogistic.entity.OtpChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SendOtpRequest(

        @NotBlank
        String verificationReference,

        @NotNull
        OtpChannel channel

) {
}