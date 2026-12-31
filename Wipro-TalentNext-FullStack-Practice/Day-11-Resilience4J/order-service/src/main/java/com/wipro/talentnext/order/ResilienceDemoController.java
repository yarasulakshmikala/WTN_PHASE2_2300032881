package com.wipro.talentnext.order;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders/demo")
@ConditionalOnProperty(name = "resilience.demo.enabled", havingValue = "true")
public class ResilienceDemoController {
    private final OrderService orderService;

    public ResilienceDemoController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Demonstrate downstream failure handling",
            description = "Generates a controlled local client failure; it does not call or disrupt the Product Service.")
    @GetMapping("/fallback")
    public OrderResponse fallback() {
        return orderService.create(new OrderRequest(Long.MAX_VALUE, 1), true);
    }
}
