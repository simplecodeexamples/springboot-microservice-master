package com.example.banking.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for sending a notification")
public record SendNotificationRequest(
        @Schema(description = "Recipient address", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String to,
        @Schema(description = "Message body", example = "Your transfer completed", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String message,
        @Schema(description = "Delivery channel", example = "EMAIL", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String channel
) {
}
