package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for withdrawal operations.
 * Uses proper typing and validation instead of Map<String, Object>.
 */
public class WithdrawRequest {
    @NotNull(message = "Account number is required")
    private Long accno;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be at least 0.01")
    private Double amount;

    public Long getAccno() {
        return accno;
    }

    public void setAccno(Long accno) {
        this.accno = accno;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}