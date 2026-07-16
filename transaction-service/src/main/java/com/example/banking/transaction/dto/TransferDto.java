package com.example.banking.transaction.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Transfer record returned after creation")
public record TransferDto(
        @Schema(description = "Transfer primary key", example = "1") Long id,
        @Schema(description = "Source account id", example = "1") Long fromAccountId,
        @Schema(description = "Destination account id", example = "2") Long toAccountId,
        @Schema(description = "Transfer amount", example = "50.00") BigDecimal amount,
        @Schema(description = "Transfer status", example = "COMPLETED") String status,
        @Schema(description = "Creation timestamp") Instant createdAt
) {
}
