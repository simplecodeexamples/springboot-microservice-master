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

@RestController
@RequestMapping("/api/v1/notifications/alerts")
public class AlertsController {
    private final AlertPublisher alertPublisher;
    private final AlertStore alertStore;

    public AlertsController(AlertPublisher alertPublisher, AlertStore alertStore) {
        this.alertPublisher = alertPublisher;
        this.alertStore = alertStore;
    }

    @PostMapping
    public ResponseEntity<Void> publish(@Valid @RequestBody PublishAlertRequest request) {
        alertPublisher.publish(new AlertMessage(request.type(), request.message(), Instant.now()));
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    public ResponseEntity<List<ReceivedAlert>> list() {
        return ResponseEntity.ok(alertStore.snapshot());
    }
}

