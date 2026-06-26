package com.example.banking.account.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BalanceUpdateRequest(
        @NotNull BigDecimal delta
) {
}

