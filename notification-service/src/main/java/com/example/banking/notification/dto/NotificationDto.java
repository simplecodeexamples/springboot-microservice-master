package com.example.banking.notification.dto;

import java.time.Instant;

/**
 * Carries notification data between the API boundary and internal layers without exposing entity classes directly.
 */

public record NotificationDto(
        String id,
        String to,
        String channel,
        String status,
        Instant createdAt
) {
}

