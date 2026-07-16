package com.example.banking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Customer summary")
public record CustomerDto(
        @Schema(description = "Customer primary key", example = "1") Long id,
        @Schema(description = "Full name", example = "Alex Smith") String fullName,
        @Schema(description = "Email address", example = "alex@example.com") String email
) {
}
