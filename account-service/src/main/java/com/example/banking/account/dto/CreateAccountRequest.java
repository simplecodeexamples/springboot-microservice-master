package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Schema(description = "Request body for opening a new account")
public record CreateAccountRequest(
        @Schema(description = "Existing customer id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long customerId,
        @Schema(description = "Branch id (optional)", example = "1") Long branchId,
        @Schema(description = "Opening balance", example = "1000.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @PositiveOrZero BigDecimal initialBalance
) {
}
