package com.wipro.talentnext.order;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        OrderStatus status) {
    static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getProductId(), order.getProductName(),
                order.getQuantity(), order.getTotalPrice(), order.getStatus());
    }
}
