package com.example.banking.notification.controller;

import com.example.banking.notification.dto.NotificationDto;
import com.example.banking.notification.dto.SendNotificationRequest;
import com.example.banking.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST endpoints for notification operations and translates HTTP calls into service or repository interactions.
 */

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
    * Handles send as part of the notification controller workflow.
    */

    @PostMapping
    public ResponseEntity<NotificationDto> send(@Valid @RequestBody SendNotificationRequest request) {
        return ResponseEntity.ok(notificationService.send(request));
    }
}

