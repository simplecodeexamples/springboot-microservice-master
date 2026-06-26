package com.example.banking.account.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Carries create branch request data between the API boundary and internal layers without exposing entity classes directly.
 */

public record CreateBranchRequest(
        @NotBlank String code,
        @NotBlank String name
) {
}

