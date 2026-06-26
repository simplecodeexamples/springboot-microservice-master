package com.example.banking.notification.kafka;

import java.time.Instant;

public record ReceivedTransferEvent(
        String key,
        String payload,
        Instant receivedAt
) {
}

