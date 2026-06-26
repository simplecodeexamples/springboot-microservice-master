package com.example.banking.account.dto;

/**
 * Carries branch data between the API boundary and internal layers without exposing entity classes directly.
 */

public record BranchDto(
        Long id,
        String code,
        String name
) {
}

