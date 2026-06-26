package com.example.banking.notification.rabbit;

import java.time.Instant;

public record AlertMessage(
        String type,
        String message,
        Instant createdAt
) {
}

