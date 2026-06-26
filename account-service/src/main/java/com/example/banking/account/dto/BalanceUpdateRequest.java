package com.example.banking.account.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Carries balance update request data between the API boundary and internal layers without exposing entity classes directly.
 */

public record BalanceUpdateRequest(
        @NotNull BigDecimal delta
) {
}

