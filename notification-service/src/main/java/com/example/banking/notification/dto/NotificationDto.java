package com.example.banking.notification.dto;

import java.time.Instant;

public record NotificationDto(
        String id,
        String to,
        String channel,
        String status,
        Instant createdAt
) {
}

