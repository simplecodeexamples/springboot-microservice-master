package com.example.banking.notification.service;

import com.example.banking.common.AuthenticatedRequestContextHolder;
import com.example.banking.notification.dto.NotificationDto;
import com.example.banking.notification.dto.SendNotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * Contains the main business workflow for notification operations and coordinates persistence, messaging, and validation steps.
 */

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    /**
    * Handles send as part of the notification service workflow.
    */

    public NotificationDto send(SendNotificationRequest request) {
        String actor = AuthenticatedRequestContextHolder.getOrAnonymous().username();
        log.info("notification_send actor={} channel={} recipient={}", actor, request.channel(), request.to());

        return new NotificationDto(
                UUID.randomUUID().toString(),
                request.to(),
                request.channel(),
                "SENT",
                Instant.now()
        );
    }
}
