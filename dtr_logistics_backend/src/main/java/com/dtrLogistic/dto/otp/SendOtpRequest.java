package com.dtrLogistic.dto.otp;

import com.dtrLogistic.entity.OtpChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SendOtpRequest {

    @NotBlank(message = "Verification reference is required")
    private String verificationReference;

    @NotNull(message = "OTP channel is required")
    private OtpChannel channel;

    public String getVerificationReference() {
        return verificationReference;
    }

    public void setVerificationReference(
            String verificationReference
    ) {
        this.verificationReference =
                verificationReference;
    }

    public OtpChannel getChannel() {
        return channel;
    }

    public void setChannel(OtpChannel channel) {
        this.channel = channel;
    }
}