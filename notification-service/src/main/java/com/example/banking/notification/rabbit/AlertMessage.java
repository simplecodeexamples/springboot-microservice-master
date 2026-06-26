package com.example.banking.notification.rabbit;

import java.time.Instant;

/**
 * Supports the RabbitMQ-based alert flow by modeling or processing alert message responsibilities.
 */

public record AlertMessage(
        String type,
        String message,
        Instant createdAt
) {
}

