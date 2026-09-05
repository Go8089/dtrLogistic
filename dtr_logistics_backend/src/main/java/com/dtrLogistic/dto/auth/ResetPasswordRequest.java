package com.dtrLogistic.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {

    @NotBlank
    private String resetReference;

    @NotBlank
    @Pattern(
        regexp = "\\d{6}",
        message = "OTP must be 6 digits"
    )
    private String otp;

    @NotBlank
    @Size(min = 8, max = 100)
    private String newPassword;

    public String getResetReference() {
        return resetReference;
    }

    public void setResetReference(String resetReference) {
        this.resetReference = resetReference;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}