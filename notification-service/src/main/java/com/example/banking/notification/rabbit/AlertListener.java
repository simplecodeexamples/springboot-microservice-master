package com.example.banking.notification.rabbit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class AlertListener {
    private final AlertStore alertStore;
    private final String routingKey;

    public AlertListener(AlertStore alertStore, @Value("${banking.rabbitmq.routing-key}") String routingKey) {
        this.alertStore = alertStore;
        this.routingKey = routingKey;
    }

    @RabbitListener(queues = "${banking.rabbitmq.queue}")
    public void onMessage(String payload) {
        alertStore.add(new ReceivedAlert(routingKey, payload, Instant.now()));
    }
}
