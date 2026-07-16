package com.example.banking.identity.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Authenticated user details from JWT")
public record MeResponse(
        @Schema(description = "Username", example = "user") String username,
        @Schema(description = "Granted roles", example = "[\"ROLE_USER\"]") List<String> roles
) {
}
