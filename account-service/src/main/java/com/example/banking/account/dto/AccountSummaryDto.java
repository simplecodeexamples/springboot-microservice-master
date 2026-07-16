package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Parallel-fetched account and branch summary for interview demo")
public record AccountSummaryDto(
        @Schema(description = "Account primary key", example = "1") Long accountId,
        @Schema(description = "Current balance", example = "1500.00") BigDecimal balance,
        @Schema(description = "Account status", example = "ACTIVE") String status,
        @Schema(description = "Branch code", example = "HQ") String branchCode,
        @Schema(description = "Branch name", example = "Headquarters") String branchName
) {
}
