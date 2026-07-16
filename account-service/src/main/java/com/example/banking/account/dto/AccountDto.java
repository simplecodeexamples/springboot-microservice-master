package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Account summary returned by account APIs")
public record AccountDto(
        @Schema(description = "Account primary key", example = "1") Long id,
        @Schema(description = "Owning customer id", example = "1") Long customerId,
        @Schema(description = "Branch id where the account is held", example = "1") Long branchId,
        @Schema(description = "Current balance", example = "1500.00") BigDecimal balance,
        @Schema(description = "Account status", example = "ACTIVE") String status,
        @Schema(description = "Creation timestamp") Instant createdAt,
        @Schema(description = "Optimistic lock version", example = "0") Long version
) {
}
