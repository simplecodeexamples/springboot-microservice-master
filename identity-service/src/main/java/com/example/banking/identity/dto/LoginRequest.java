package com.example.banking.identity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Carries login request data between the API boundary and internal layers without exposing entity classes directly.
 */

public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}

