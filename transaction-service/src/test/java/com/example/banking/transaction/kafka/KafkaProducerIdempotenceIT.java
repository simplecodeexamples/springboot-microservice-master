package com.example.banking.transaction.kafka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "eureka.client.enabled=false"
})
class KafkaProducerIdempotenceIT {
    @Autowired
    private Properties kafkaProducerProperties;

    @Test
    void enablesIdempotentProducerSettings() {
        assertThat(kafkaProducerProperties.get("enable.idempotence")).isEqualTo(true);
        assertThat(kafkaProducerProperties.get("acks")).isEqualTo("all");
        assertThat(kafkaProducerProperties.get("max.in.flight.requests.per.connection")).isEqualTo(5);
        assertThat(kafkaProducerProperties.get("retries")).isEqualTo(Integer.MAX_VALUE);
    }
}
