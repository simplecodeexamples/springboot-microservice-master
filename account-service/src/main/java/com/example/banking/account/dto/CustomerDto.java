package com.example.banking.account.dto;

/**
 * Carries customer data between the API boundary and internal layers without exposing entity classes directly.
 */

public record CustomerDto(
        Long id,
        String fullName,
        String email
) {
}

