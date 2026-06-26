package com.example.banking.notification.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Supports the RabbitMQ alert flow by modeling or processing alert publisher responsibilities.
 */

@Component
public class AlertPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String exchange;
    private final String routingKey;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public AlertPublisher(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper,
            @Value("${banking.rabbitmq.exchange}") String exchange,
            @Value("${banking.rabbitmq.routing-key}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    /**
    * Publishes the message to the configured broker so downstream consumers can react asynchronously.
    */

    public void publish(AlertMessage message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, toJson(message));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize rabbitmq payload", e);
        }
    }
}

