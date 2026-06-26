package com.example.banking.account.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Carries create customer request data between the API boundary and internal layers without exposing entity classes directly.
 */

public record CreateCustomerRequest(
        @NotBlank String fullName,
        String email
) {
}

