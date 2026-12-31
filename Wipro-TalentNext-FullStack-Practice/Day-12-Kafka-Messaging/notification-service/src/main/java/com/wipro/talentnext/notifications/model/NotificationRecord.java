package com.wipro.talentnext.notifications.model;

import java.math.BigDecimal;
import java.time.Instant;

public record NotificationRecord(
        String notificationId,
        String orderId,
        String customerName,
        String productName,
        int quantity,
        BigDecimal price,
        String message,
        Instant receivedAt
) {
}
