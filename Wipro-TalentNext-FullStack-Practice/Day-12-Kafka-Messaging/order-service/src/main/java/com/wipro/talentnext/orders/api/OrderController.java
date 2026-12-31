package com.wipro.talentnext.orders.api;

import com.wipro.talentnext.orders.model.Order;
import com.wipro.talentnext.orders.service.OrderService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Create and retrieve orders.")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an order", description = "Validates an order, publishes an ORDER_CREATED event, and returns the accepted order.")
    @ApiResponse(responseCode = "201", description = "Order accepted and event acknowledged by Kafka",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(name = "Created order",
                    value = "{\"orderId\":\"42a83e08-04c3-4f4a-a55e-218b86a36ecf\",\"customerName\":\"Avery Johnson\",\"productName\":\"Wireless Headphones\",\"quantity\":2,\"price\":79.95,\"status\":\"CREATED\",\"createdAt\":\"2026-12-31T04:30:00Z\"}")))
    public Order createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping
    @Operation(summary = "List orders", description = "Lists orders accepted by this in-memory order-service instance.")
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get an order", description = "Returns one order by its generated ID.")
    public Order getOrder(@PathVariable String orderId) {
        return orderService.getOrder(orderId);
    }

    @GetMapping("/health")
    @Operation(summary = "Order service health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "order-service");
    }
}
