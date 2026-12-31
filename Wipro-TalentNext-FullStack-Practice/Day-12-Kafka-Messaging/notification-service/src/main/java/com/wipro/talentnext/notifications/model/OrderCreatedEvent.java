package com.wipro.talentnext.notifications.model;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String customerName,
        String productName,
        int quantity,
        BigDecimal price,
        String eventType,
        Instant timestamp
) {
}
