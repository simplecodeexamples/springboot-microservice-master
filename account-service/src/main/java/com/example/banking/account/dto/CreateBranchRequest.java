package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for creating a branch")
public record CreateBranchRequest(
        @Schema(description = "Unique branch code", example = "HQ", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String code,
        @Schema(description = "Branch display name", example = "Headquarters", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String name
) {
}
