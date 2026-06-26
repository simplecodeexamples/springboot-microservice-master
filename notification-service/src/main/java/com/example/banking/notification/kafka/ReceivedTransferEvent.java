package com.example.banking.notification.kafka;

import java.time.Instant;

/**
 * Supports the Kafka-based event flow by modeling or processing received transfer event responsibilities.
 */

public record ReceivedTransferEvent(
        String key,
        String payload,
        Instant receivedAt
) {
}

