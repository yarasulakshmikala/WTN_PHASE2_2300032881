package com.wipro.talentnext.orders.service;

import com.wipro.talentnext.orders.api.CreateOrderRequest;
import com.wipro.talentnext.orders.exception.KafkaPublishException;
import com.wipro.talentnext.orders.exception.OrderNotFoundException;
import com.wipro.talentnext.orders.model.Order;
import com.wipro.talentnext.orders.model.OrderCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderEventPublisher eventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(eventPublisher);
    }

    @Test
    void createOrderPublishesEventAndStoresOrder() {
        Order order = orderService.createOrder(validRequest());

        assertNotNull(order.orderId());
        assertEquals("CREATED", order.status());
        assertEquals("Avery Johnson", order.customerName());
        assertEquals(1, orderService.getAllOrders().size());

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(eventPublisher).publish(eventCaptor.capture());
        assertEquals(order.orderId(), eventCaptor.getValue().orderId());
        assertEquals("ORDER_CREATED", eventCaptor.getValue().eventType());
        assertNotNull(eventCaptor.getValue().eventId());
    }

    @Test
    void failedPublishDoesNotStoreOrder() {
        doThrow(new KafkaPublishException("broker unavailable", new IllegalStateException()))
                .when(eventPublisher).publish(org.mockito.ArgumentMatchers.any());

        assertThrows(KafkaPublishException.class, () -> orderService.createOrder(validRequest()));
        assertEquals(List.of(), orderService.getAllOrders());
    }

    @Test
    void retrievesOrderByIdAndReportsUnknownId() {
        Order created = orderService.createOrder(validRequest());

        assertEquals(created, orderService.getOrder(created.orderId()));
        assertThrows(OrderNotFoundException.class, () -> orderService.getOrder("missing"));
    }

    private CreateOrderRequest validRequest() {
        return new CreateOrderRequest("Avery Johnson", "Wireless Headphones", 2, new BigDecimal("79.95"));
    }
}
