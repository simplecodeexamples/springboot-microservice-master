package com.example.banking.notification.rabbit;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Supports the RabbitMQ alert flow by modeling or processing alert store responsibilities.
 */

@Component
public class AlertStore {
    private final List<ReceivedAlert> alerts = new ArrayList<>();

    /**
    * Handles add as part of the alert store workflow.
    */

    public synchronized void add(ReceivedAlert alert) {
        alerts.add(alert);
        if (alerts.size() > 200) {
            alerts.subList(0, alerts.size() - 200).clear();
        }
    }

    /**
    * Handles snapshot as part of the alert store workflow.
    */

    public synchronized List<ReceivedAlert> snapshot() {
        return List.copyOf(alerts);
    }
}

