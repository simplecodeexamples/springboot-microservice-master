package com.example.banking.account.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Carries create account request data between the API boundary and internal layers without exposing entity classes directly.
 */

public record CreateAccountRequest(
        @NotNull Long customerId,
        Long branchId,
        @NotNull @PositiveOrZero BigDecimal initialBalance
) {
}
