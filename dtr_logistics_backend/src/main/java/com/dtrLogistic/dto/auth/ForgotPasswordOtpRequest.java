package com.dtrLogistic.dto.auth;

import com.dtrLogistic.entity.OtpChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ForgotPasswordOtpRequest {

    @NotBlank
    private String resetReference;

    @NotNull
    private OtpChannel channel;

    public String getResetReference() {
        return resetReference;
    }

    public void setResetReference(String resetReference) {
        this.resetReference = resetReference;
    }

    public OtpChannel getChannel() {
        return channel;
    }

    public void setChannel(OtpChannel channel) {
        this.channel = channel;
    }
}