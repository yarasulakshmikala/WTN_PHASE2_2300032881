package com.wipro.talentnext.orders.service;

import com.wipro.talentnext.orders.exception.KafkaPublishException;
import com.wipro.talentnext.orders.model.OrderCreatedEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderEventPublisherTest {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);

    private OrderEventPublisher publisher;
    private OrderCreatedEvent event;

    @BeforeEach
    void setUp() {
        publisher = new OrderEventPublisher(kafkaTemplate, "order-created");
        event = new OrderCreatedEvent("event-1", "order-1", "Avery Johnson",
                "Wireless Headphones", 2, new BigDecimal("79.95"),
                "ORDER_CREATED", Instant.parse("2026-01-01T10:00:00Z"));
    }

    @Test
    void publishesEventUsingTopicAndOrderKey() {
        @SuppressWarnings("unchecked")
        SendResult<String, Object> sendResult = mock(SendResult.class);
        RecordMetadata metadata = new RecordMetadata(new TopicPartition("order-created", 0), 0, 0,
                System.currentTimeMillis(), 0, 0);
        when(sendResult.getRecordMetadata()).thenReturn(metadata);
        when(kafkaTemplate.send(eq("order-created"), eq("order-1"), eq(event)))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        publisher.publish(event);

        verify(kafkaTemplate).send("order-created", "order-1", event);
    }

    @Test
    void reportsBrokerFailureInsteadOfAcknowledgingPublish() {
        when(kafkaTemplate.send(eq("order-created"), eq("order-1"), eq(event)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));

        assertThrows(KafkaPublishException.class, () -> publisher.publish(event));
    }
}
