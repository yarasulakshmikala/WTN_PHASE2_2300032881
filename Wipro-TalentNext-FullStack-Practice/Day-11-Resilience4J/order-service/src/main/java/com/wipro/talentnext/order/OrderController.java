package com.wipro.talentnext.order;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Place order",
            description = "Looks up the product with resilience protections and stores an order only after a successful lookup.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @io.swagger.v3.oas.annotations.media.Content(examples =
                    @io.swagger.v3.oas.annotations.media.ExampleObject(
                            value = "{\"productId\":1,\"quantity\":2}"))),
            responses = @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "Order placed",
                    content = @io.swagger.v3.oas.annotations.media.Content(examples =
                    @io.swagger.v3.oas.annotations.media.ExampleObject(
                            value = "{\"id\":1,\"productId\":1,\"productName\":\"Keyboard\",\"quantity\":2,\"totalPrice\":159.98,\"status\":\"PLACED\"}"))))
    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        OrderResponse order = orderService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(order.id()).toUri();
        return ResponseEntity.created(location).body(order);
    }

    @Operation(summary = "List orders")
    @GetMapping
    public List<OrderResponse> findAll() {
        return orderService.findAll();
    }

    @Operation(summary = "Get order by ID")
    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @Operation(summary = "List orders for a product")
    @GetMapping("/product/{productId}")
    public List<OrderResponse> findByProductId(@PathVariable Long productId) {
        return orderService.findByProductId(productId);
    }

    @Operation(summary = "Inspect resilience metrics")
    @GetMapping("/resilience-status")
    public OrderService.ResilienceStatus resilienceStatus() {
        return orderService.resilienceStatus();
    }
}
