package com.wipro.talentnext.notifications.api;

import com.wipro.talentnext.notifications.exception.NotificationNotFoundException;
import com.wipro.talentnext.notifications.model.NotificationRecord;
import com.wipro.talentnext.notifications.service.OrderNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderNotificationService notificationService;

    @Test
    void listsNotificationsAndReturnsNotificationByOrderId() throws Exception {
        NotificationRecord notification = sampleNotification();
        when(notificationService.getAll()).thenReturn(List.of(notification));
        when(notificationService.getByOrderId("order-123")).thenReturn(notification);

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value("order-123"));
        mockMvc.perform(get("/api/notifications/order-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Avery Johnson"));
    }

    @Test
    void returnsNotFoundForUnknownNotification() throws Exception {
        when(notificationService.getByOrderId("missing"))
                .thenThrow(new NotificationNotFoundException("missing"));

        mockMvc.perform(get("/api/notifications/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Notification not found for order: missing"));
    }

    @Test
    void exposesHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/notifications/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("notification-service"));
    }

    private NotificationRecord sampleNotification() {
        return new NotificationRecord("notification-1", "order-123", "Avery Johnson",
                "Wireless Headphones", 2, new BigDecimal("79.95"),
                "Order order-123 confirmed for Avery Johnson",
                Instant.parse("2026-01-01T10:00:00Z"));
    }
}
