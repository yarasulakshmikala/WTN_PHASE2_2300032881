package com.wipro.talentnext.orders.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Order(
        String orderId,
        String customerName,
        String productName,
        int quantity,
        BigDecimal price,
        String status,
        Instant createdAt
) {
}
