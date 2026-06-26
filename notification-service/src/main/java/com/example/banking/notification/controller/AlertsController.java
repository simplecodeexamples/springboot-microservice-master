package com.example.banking.notification.controller;

import com.example.banking.notification.rabbit.AlertMessage;
import com.example.banking.notification.rabbit.AlertPublisher;
import com.example.banking.notification.rabbit.AlertStore;
import com.example.banking.notification.rabbit.PublishAlertRequest;
import com.example.banking.notification.rabbit.ReceivedAlert;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/**
 * Exposes REST endpoints for alerts operations and translates HTTP calls into service or repository interactions.
 */

@RestController
@RequestMapping("/api/v1/notifications/alerts")
public class AlertsController {
    private final AlertPublisher alertPublisher;
    private final AlertStore alertStore;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AlertsController(AlertPublisher alertPublisher, AlertStore alertStore) {
        this.alertPublisher = alertPublisher;
        this.alertStore = alertStore;
    }

    /**
    * Publishes the message to the configured broker so downstream consumers can react asynchronously.
    */

    @PostMapping
    public ResponseEntity<Void> publish(@Valid @RequestBody PublishAlertRequest request) {
        alertPublisher.publish(new AlertMessage(request.type(), request.message(), Instant.now()));
        return ResponseEntity.accepted().build();
    }

    /**
    * Lists the available data so callers can inspect the current state.
    */

    @GetMapping
    public ResponseEntity<List<ReceivedAlert>> list() {
        return ResponseEntity.ok(alertStore.snapshot());
    }
}

