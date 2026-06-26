package com.example.banking.notification.rabbit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlertPublisherTest {
    @Test
    void publishesJsonToExchangeWithRoutingKey() throws Exception {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        ObjectMapper objectMapper = mock(ObjectMapper.class);

        String exchange = "banking.exchange";
        String routingKey = "banking.notifications";

        AlertPublisher publisher = new AlertPublisher(rabbitTemplate, objectMapper, exchange, routingKey);

        AlertMessage message = new AlertMessage("LOW_BALANCE", "balance below threshold", Instant.parse("2026-01-01T00:00:00Z"));
        when(objectMapper.writeValueAsString(message)).thenReturn("{\"type\":\"LOW_BALANCE\"}");

        publisher.publish(message);

        verify(rabbitTemplate).convertAndSend(exchange, routingKey, "{\"type\":\"LOW_BALANCE\"}");
    }
}

