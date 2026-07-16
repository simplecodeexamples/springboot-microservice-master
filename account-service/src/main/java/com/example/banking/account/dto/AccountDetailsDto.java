package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Account with joined customer and branch details")
public record AccountDetailsDto(
        @Schema(description = "Account primary key", example = "1") Long id,
        @Schema(description = "Owning customer id", example = "1") Long customerId,
        @Schema(description = "Customer full name", example = "Alex Smith") String customerName,
        @Schema(description = "Customer email", example = "alex@example.com") String customerEmail,
        @Schema(description = "Branch id", example = "1") Long branchId,
        @Schema(description = "Branch code", example = "HQ") String branchCode,
        @Schema(description = "Branch name", example = "Headquarters") String branchName,
        @Schema(description = "Current balance", example = "1500.00") BigDecimal balance,
        @Schema(description = "Account status", example = "ACTIVE") String status,
        @Schema(description = "Creation timestamp") Instant createdAt,
        @Schema(description = "Optimistic lock version", example = "0") Long version
) {
}
