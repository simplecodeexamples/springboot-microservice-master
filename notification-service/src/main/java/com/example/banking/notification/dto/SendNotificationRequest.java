package com.example.banking.notification.dto;

import jakarta.validation.constraints.NotBlank;

public record SendNotificationRequest(
        @NotBlank String to,
        @NotBlank String message,
        @NotBlank String channel
) {
}

