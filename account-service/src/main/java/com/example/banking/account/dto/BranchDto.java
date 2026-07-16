package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Bank branch summary")
public record BranchDto(
        @Schema(description = "Branch primary key", example = "1") Long id,
        @Schema(description = "Unique branch code", example = "HQ") String code,
        @Schema(description = "Branch display name", example = "Headquarters") String name
) {
}
