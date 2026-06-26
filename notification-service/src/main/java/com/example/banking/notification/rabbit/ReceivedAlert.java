package com.example.banking.notification.rabbit;

import java.time.Instant;

public record ReceivedAlert(
        String routingKey,
        String payload,
        Instant receivedAt
) {
}

