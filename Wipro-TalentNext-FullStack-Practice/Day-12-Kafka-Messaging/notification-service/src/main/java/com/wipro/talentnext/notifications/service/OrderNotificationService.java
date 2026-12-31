package com.wipro.talentnext.notifications.service;

import com.wipro.talentnext.notifications.exception.NotificationNotFoundException;
import com.wipro.talentnext.notifications.model.NotificationRecord;
import com.wipro.talentnext.notifications.model.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class OrderNotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderNotificationService.class);

    private final ConcurrentMap<String, NotificationRecord> notifications = new ConcurrentHashMap<>();

    public NotificationRecord process(OrderCreatedEvent event) {
        if (event == null
                || isBlank(event.eventId())
                || isBlank(event.orderId())
                || isBlank(event.customerName())
                || isBlank(event.productName())
                || event.quantity() <= 0
                || event.price() == null
                || event.price().signum() <= 0
                || !"ORDER_CREATED".equals(event.eventType())
                || event.timestamp() == null) {
            throw new IllegalArgumentException("Invalid ORDER_CREATED event");
        }

        NotificationRecord notification = new NotificationRecord(
                UUID.randomUUID().toString(),
                event.orderId(),
                event.customerName(),
                event.productName(),
                event.quantity(),
                event.price(),
                "Order " + event.orderId() + " confirmed for " + event.customerName(),
                Instant.now()
        );
        NotificationRecord existing = notifications.putIfAbsent(event.orderId(), notification);
        NotificationRecord accepted = existing == null ? notification : existing;
        if (existing == null) {
            LOGGER.info("Order confirmation notification simulated: customer={} orderId={} product={} quantity={} price={}",
                    accepted.customerName(), accepted.orderId(), accepted.productName(),
                    accepted.quantity(), accepted.price());
        } else {
            LOGGER.info("Ignoring duplicate order event for orderId={}", event.orderId());
        }
        return accepted;
    }

    public List<NotificationRecord> getAll() {
        return notifications.values().stream()
                .sorted(Comparator.comparing(NotificationRecord::receivedAt).reversed())
                .toList();
    }

    public NotificationRecord getByOrderId(String orderId) {
        NotificationRecord notification = notifications.get(orderId);
        if (notification == null) {
            throw new NotificationNotFoundException(orderId);
        }
        return notification;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
