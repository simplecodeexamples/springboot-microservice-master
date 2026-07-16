package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for creating a customer")
public record CreateCustomerRequest(
        @Schema(description = "Full name", example = "Alex Smith", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String fullName,
        @Schema(description = "Email address", example = "alex@example.com") String email
) {
}
