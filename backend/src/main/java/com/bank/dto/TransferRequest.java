package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for transfer operations.
 * Uses proper typing and validation instead of Map<String, Object>.
 */
public class TransferRequest {
    @NotNull(message = "Destination account number is required")
    private Long toAccno;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be at least 0.01")
    private Double amount;

    public Long getToAccno() {
        return toAccno;
    }

    public void setToAccno(Long toAccno) {
        this.toAccno = toAccno;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}