package com.example.banking.transaction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Request body for creating a money transfer")
public record CreateTransferRequest(
        @Schema(description = "Source account id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long fromAccountId,
        @Schema(description = "Destination account id", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long toAccountId,
        @Schema(description = "Amount to transfer", example = "50.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Positive BigDecimal amount
) {
}
