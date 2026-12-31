package com.wipro.talentnext.notifications.api;

import com.wipro.talentnext.notifications.exception.NotificationNotFoundException;
import com.wipro.talentnext.notifications.model.NotificationRecord;
import com.wipro.talentnext.notifications.service.OrderNotificationService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "View simulated order confirmation notifications.")
public class NotificationController {

    private final OrderNotificationService notificationService;

    public NotificationController(OrderNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "List notifications", description = "Lists notifications consumed asynchronously from Kafka.")
    public List<NotificationRecord> getAll() {
        return notificationService.getAll();
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get notification by order ID")
    @ApiResponse(responseCode = "200", description = "Notification consumed for the order",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(name = "Order notification",
                    value = "{\"notificationId\":\"notification-uuid\",\"orderId\":\"order-uuid\",\"customerName\":\"Avery Johnson\",\"productName\":\"Wireless Headphones\",\"quantity\":2,\"price\":79.95,\"message\":\"Order order-uuid confirmed for Avery Johnson\",\"receivedAt\":\"2026-12-31T04:30:01Z\"}")))
    public NotificationRecord getByOrderId(@PathVariable String orderId) {
        return notificationService.getByOrderId(orderId);
    }

    @GetMapping("/health")
    @Operation(summary = "Notification service health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "notification-service");
    }
}

@RestControllerAdvice
class NotificationExceptionHandler {

    @ExceptionHandler(NotificationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleNotFound(NotificationNotFoundException exception) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "status", HttpStatus.NOT_FOUND.value(),
                "error", "Not Found",
                "message", exception.getMessage()
        );
    }
}
