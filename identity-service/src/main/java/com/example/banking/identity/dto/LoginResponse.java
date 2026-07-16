package com.example.banking.identity.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT token returned after successful login")
public record LoginResponse(
        @Schema(description = "JWT access token") String accessToken,
        @Schema(description = "Token type", example = "Bearer") String tokenType
) {
}
