package com.example.banking.identity.dto;

public record LoginResponse(
        String accessToken,
        String tokenType
) {
}

