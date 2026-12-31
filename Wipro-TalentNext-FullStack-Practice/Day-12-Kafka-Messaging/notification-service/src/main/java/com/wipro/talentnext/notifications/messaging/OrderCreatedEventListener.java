package com.wipro.talentnext.notifications.messaging;

import com.wipro.talentnext.notifications.model.OrderCreatedEvent;
import com.wipro.talentnext.notifications.service.OrderNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderCreatedEventListener.class);

    private final OrderNotificationService notificationService;

    public OrderCreatedEventListener(OrderNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${app.kafka.topic.order-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCreated(OrderCreatedEvent event) {
        LOGGER.info("Received ORDER_CREATED event eventId={} orderId={}", event.eventId(), event.orderId());
        notificationService.process(event);
    }
}
