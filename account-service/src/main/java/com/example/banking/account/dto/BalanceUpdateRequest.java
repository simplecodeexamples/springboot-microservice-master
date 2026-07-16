package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Balance adjustment applied to an account")
public record BalanceUpdateRequest(
        @Schema(description = "Amount to add (negative to debit)", example = "10.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull BigDecimal delta
) {
}
