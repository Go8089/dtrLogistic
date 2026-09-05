package com.dtrLogistic.dto.quote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RejectQuoteRequest {

    @NotBlank
    @Size(max = 1000)
    private String rejectionReason;

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}