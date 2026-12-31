package com.agriconnect.dto.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VerifyPaymentRequest {
    @NotNull(message = "Payment outcome (simulateSuccess) is required")
    private Boolean simulateSuccess;

    @Size(max = 300)
    private String failureReason;

    public Boolean getSimulateSuccess() { return simulateSuccess; }
    public void setSimulateSuccess(Boolean simulateSuccess) { this.simulateSuccess = simulateSuccess; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
}
