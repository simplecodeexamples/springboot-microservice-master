package com.example.banking.notification.rabbit;

import java.time.Instant;

/**
 * Supports the RabbitMQ-based alert flow by modeling or processing received alert responsibilities.
 */

public record ReceivedAlert(
        String routingKey,
        String payload,
        Instant receivedAt
) {
}

