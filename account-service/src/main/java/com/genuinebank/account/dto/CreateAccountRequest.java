package com.genuinebank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateAccountRequest {
    @NotNull
    private UUID customerId;
    @NotBlank
    private String accountType; // CHECKING or SAVINGS
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal initialDeposit;
}