package com.example.banking.transaction.kafka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "eureka.client.enabled=false"
})
class KafkaProducerIdempotenceIT {
    @Autowired
    private ProducerFactory<String, String> producerFactory;

    @Test
    void enablesIdempotentProducerSettings() {
        assertThat(producerFactory).isInstanceOf(DefaultKafkaProducerFactory.class);
        DefaultKafkaProducerFactory<String, String> factory = (DefaultKafkaProducerFactory<String, String>) producerFactory;

        Map<String, Object> props = factory.getConfigurationProperties();

        assertThat(props.get("enable.idempotence")).isEqualTo(true);
        assertThat(props.get("acks")).isEqualTo("all");
        assertThat(props.get("max.in.flight.requests.per.connection")).isEqualTo(5);
        assertThat(props.get("retries")).isEqualTo(2147483647);
    }
}

