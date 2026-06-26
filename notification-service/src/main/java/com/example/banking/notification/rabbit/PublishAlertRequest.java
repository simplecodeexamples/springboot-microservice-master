package com.example.banking.notification.rabbit;

import jakarta.validation.constraints.NotBlank;

public record PublishAlertRequest(
        @NotBlank String type,
        @NotBlank String message
) {
}

