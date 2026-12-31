package com.wipro.talentnext.orders.service;

import com.wipro.talentnext.orders.exception.KafkaPublishException;
import com.wipro.talentnext.orders.model.OrderCreatedEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class OrderEventPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderEventPublisher.class);
    private static final long PUBLISH_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public OrderEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topic.order-created}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(OrderCreatedEvent event) {
        try {
            SendResult<String, Object> result = kafkaTemplate.send(topic, event.orderId(), event)
                    .get(PUBLISH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            RecordMetadata metadata = result.getRecordMetadata();
            LOGGER.info("Published eventId={} orderId={} topic={} partition={} offset={}",
                    event.eventId(), event.orderId(), metadata.topic(), metadata.partition(), metadata.offset());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new KafkaPublishException("Interrupted while publishing order event to Kafka", exception);
        } catch (ExecutionException | TimeoutException | RuntimeException exception) {
            LOGGER.error("Failed to publish order event for orderId={}", event.orderId(), exception);
            throw new KafkaPublishException("Could not publish order event to Kafka", exception);
        }
    }
}
