package com.example.banking.notification.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Carries send notification request data between the API boundary and internal layers without exposing entity classes directly.
 */

public record SendNotificationRequest(
        @NotBlank String to,
        @NotBlank String message,
        @NotBlank String channel
) {
}

