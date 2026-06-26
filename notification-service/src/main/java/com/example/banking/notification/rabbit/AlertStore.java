package com.example.banking.notification.rabbit;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AlertStore {
    private final List<ReceivedAlert> alerts = new ArrayList<>();

    public synchronized void add(ReceivedAlert alert) {
        alerts.add(alert);
        if (alerts.size() > 200) {
            alerts.subList(0, alerts.size() - 200).clear();
        }
    }

    public synchronized List<ReceivedAlert> snapshot() {
        return List.copyOf(alerts);
    }
}

