package com.example.banking.notification.kafka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"transactions"})
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "banking.kafka.topic.transfers=transactions"
})
class TransferEventsListenerIT {
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private TransferEventStore transferEventStore;

    @Test
    void consumesTransferEventIntoStore() throws Exception {
        kafkaTemplate.send("transactions", "1", "{\"transferId\":1}").get();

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
                });
    }
}

