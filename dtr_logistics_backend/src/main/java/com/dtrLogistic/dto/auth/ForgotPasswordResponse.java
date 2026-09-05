package com.dtrLogistic.dto.auth;

public class ForgotPasswordResponse {

    private String resetReference;
    private String message;

    public ForgotPasswordResponse(String resetReference, String message) {
        this.resetReference = resetReference;
        this.message = message;
    }

    public String getResetReference() {
        return resetReference;
    }

    public String getMessage() {
        return message;
    }
}