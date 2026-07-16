package com.example.banking.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Notification delivery record")
public record NotificationDto(
        @Schema(description = "Notification id") String id,
        @Schema(description = "Recipient", example = "user@example.com") String to,
        @Schema(description = "Delivery channel", example = "EMAIL") String channel,
        @Schema(description = "Delivery status", example = "SENT") String status,
        @Schema(description = "Creation timestamp") Instant createdAt
) {
}
