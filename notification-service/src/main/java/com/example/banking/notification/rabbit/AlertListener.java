package com.example.banking.notification.rabbit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Supports the RabbitMQ alert flow by modeling or processing alert listener responsibilities.
 */

@Component
public class AlertListener {
    private final AlertStore alertStore;
    private final String routingKey;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AlertListener(AlertStore alertStore, @Value("${banking.rabbitmq.routing-key}") String routingKey) {
        this.alertStore = alertStore;
        this.routingKey = routingKey;
    }

    /**
    * Handles on message as part of the alert listener workflow.
    */

    @RabbitListener(queues = "${banking.rabbitmq.queue}")
    public void onMessage(String payload) {
        alertStore.add(new ReceivedAlert(routingKey, payload, Instant.now()));
    }
}
