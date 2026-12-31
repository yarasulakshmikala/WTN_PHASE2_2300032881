package com.wipro.talentnext.notifications.messaging;

import com.wipro.talentnext.notifications.model.OrderCreatedEvent;
import com.wipro.talentnext.notifications.service.OrderNotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderCreatedEventListenerTest {

    @Mock
    private OrderNotificationService notificationService;

    @InjectMocks
    private OrderCreatedEventListener listener;

    @Test
    void forwardsConsumedEventForProcessing() {
        OrderCreatedEvent event = new OrderCreatedEvent("event-1", "order-1", "Avery",
                "Headphones", 1, new BigDecimal("10.00"), "ORDER_CREATED", Instant.now());

        listener.onOrderCreated(event);

        verify(notificationService).process(event);
    }

    @Test
    void processingFailureIsPropagatedForKafkaRetry() {
        OrderCreatedEvent event = new OrderCreatedEvent("event-1", "order-1", "Avery",
                "Headphones", 0, new BigDecimal("10.00"), "ORDER_CREATED", Instant.now());
        when(notificationService.process(event)).thenThrow(new IllegalArgumentException("Invalid event"));

        assertThrows(IllegalArgumentException.class, () -> listener.onOrderCreated(event));
    }
}
