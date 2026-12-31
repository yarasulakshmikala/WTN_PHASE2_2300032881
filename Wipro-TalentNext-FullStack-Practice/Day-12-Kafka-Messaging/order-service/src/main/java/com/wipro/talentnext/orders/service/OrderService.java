package com.wipro.talentnext.orders.service;

import com.wipro.talentnext.orders.api.CreateOrderRequest;
import com.wipro.talentnext.orders.exception.OrderNotFoundException;
import com.wipro.talentnext.orders.model.Order;
import com.wipro.talentnext.orders.model.OrderCreatedEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class OrderService {

    private final ConcurrentMap<String, Order> orders = new ConcurrentHashMap<>();
    private final OrderEventPublisher eventPublisher;

    public OrderService(OrderEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public Order createOrder(CreateOrderRequest request) {
        Instant now = Instant.now();
        Order order = new Order(
                UUID.randomUUID().toString(),
                request.customerName().trim(),
                request.productName().trim(),
                request.quantity(),
                request.price(),
                "CREATED",
                now
        );
        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                order.orderId(),
                order.customerName(),
                order.productName(),
                order.quantity(),
                order.price(),
                "ORDER_CREATED",
                now
        );

        eventPublisher.publish(event);
        orders.put(order.orderId(), order);
        return order;
    }

    public List<Order> getAllOrders() {
        return orders.values().stream()
                .sorted(Comparator.comparing(Order::createdAt).reversed())
                .toList();
    }

    public Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException(orderId);
        }
        return order;
    }
}
