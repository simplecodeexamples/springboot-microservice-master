package com.example.banking.account.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotNull Long customerId,
        Long branchId,
        @NotNull @PositiveOrZero BigDecimal initialBalance
) {
}
