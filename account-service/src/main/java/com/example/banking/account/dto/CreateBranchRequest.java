package com.example.banking.account.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBranchRequest(
        @NotBlank String code,
        @NotBlank String name
) {
}

