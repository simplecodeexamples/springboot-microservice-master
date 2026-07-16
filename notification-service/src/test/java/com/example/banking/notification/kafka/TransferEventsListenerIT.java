package com.example.banking.notification.kafka;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"transactions"})
@TestPropertySource(properties = {
        "banking.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "banking.kafka.topic.transfers=transactions",
        "banking.kafka.consumer.enabled=true"
})
class TransferEventsListenerIT {
    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private TransferEventStore transferEventStore;

    private KafkaProducer<String, String> producer;

    @AfterEach
    void tearDown() {
        if (producer != null) {
            producer.close();
        }
    }

    @Test
    void consumesTransferEventIntoStore() throws Exception {
        producer = newProducer();
        producer.send(new ProducerRecord<>("transactions", "1", "{\"transferId\":1}")).get();
        producer.flush();

        for (int i = 0; i < 50; i++) {
            if (!transferEventStore.snapshot().isEmpty()) {
                break;
            }
            Thread.sleep(50);
        }

        assertThat(transferEventStore.snapshot())
                .anySatisfy(e -> {
                    assertThat(e.key()).isEqualTo("1");
                    assertThat(e.payload()).isEqualTo("{\"transferId\":1}");
                    assertThat(e.processingError()).isFalse();
                });
    }

    private KafkaProducer<String, String> newProducer() {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafkaBroker.getBrokersAsString());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        return new KafkaProducer<>(props);
    }
}
