package com.example.banking.notification.rabbit;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    @Bean
    public TopicExchange bankingExchange(@Value("${banking.rabbitmq.exchange}") String exchange) {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue bankingNotificationsQueue(@Value("${banking.rabbitmq.queue}") String queue) {
        return new Queue(queue, true);
    }

    @Bean
    public Binding bankingNotificationsBinding(
            Queue bankingNotificationsQueue,
            TopicExchange bankingExchange,
            @Value("${banking.rabbitmq.routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(bankingNotificationsQueue).to(bankingExchange).with(routingKey);
    }
}

