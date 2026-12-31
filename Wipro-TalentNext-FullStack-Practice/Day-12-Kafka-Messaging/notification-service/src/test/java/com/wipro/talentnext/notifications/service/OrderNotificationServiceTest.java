package com.wipro.talentnext.notifications.service;

import com.wipro.talentnext.notifications.exception.NotificationNotFoundException;
import com.wipro.talentnext.notifications.model.NotificationRecord;
import com.wipro.talentnext.notifications.model.OrderCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderNotificationServiceTest {

    private OrderNotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new OrderNotificationService();
    }

    @Test
    void validOrderEventCreatesNotification() {
        NotificationRecord notification = notificationService.process(validEvent());

        assertEquals("order-123", notification.orderId());
        assertEquals("Avery Johnson", notification.customerName());
        assertEquals(1, notificationService.getAll().size());
        assertEquals(notification, notificationService.getByOrderId("order-123"));
        assertNotNull(notification.notificationId());
    }

    @Test
    void duplicateOrderEventIsIdempotent() {
        NotificationRecord first = notificationService.process(validEvent());
        NotificationRecord second = notificationService.process(validEvent());

        assertEquals(first, second);
        assertEquals(1, notificationService.getAll().size());
    }

    @Test
    void malformedOrderEventFailsAndDoesNotCreateNotification() {
        OrderCreatedEvent malformed = new OrderCreatedEvent("event-1", " ", "Avery",
                "Headphones", 1, new BigDecimal("10.00"), "ORDER_CREATED", Instant.now());

        assertThrows(IllegalArgumentException.class, () -> notificationService.process(malformed));
        assertEquals(0, notificationService.getAll().size());
    }

    @Test
    void nullEventFailsAndUnknownNotificationIsNotFound() {
        assertThrows(IllegalArgumentException.class, () -> notificationService.process(null));
        assertThrows(NotificationNotFoundException.class, () -> notificationService.getByOrderId("missing"));
    }

    private OrderCreatedEvent validEvent() {
        return new OrderCreatedEvent("event-1", "order-123", "Avery Johnson",
                "Wireless Headphones", 2, new BigDecimal("79.95"),
                "ORDER_CREATED", Instant.parse("2026-01-01T10:00:00Z"));
    }
}
