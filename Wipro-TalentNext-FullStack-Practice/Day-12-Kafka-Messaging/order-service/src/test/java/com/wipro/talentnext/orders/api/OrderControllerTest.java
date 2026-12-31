package com.wipro.talentnext.orders.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.talentnext.orders.exception.KafkaPublishException;
import com.wipro.talentnext.orders.exception.OrderNotFoundException;
import com.wipro.talentnext.orders.model.Order;
import com.wipro.talentnext.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    @Test
    void createsValidOrder() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest("Avery Johnson", "Wireless Headphones", 2,
                new BigDecimal("79.95"));
        when(orderService.createOrder(request)).thenReturn(sampleOrder());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value("order-123"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void rejectsInvalidOrderAndIncludesFieldErrors() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":" ","productName":"","quantity":0,"price":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.customerName").exists())
                .andExpect(jsonPath("$.validationErrors.productName").exists())
                .andExpect(jsonPath("$.validationErrors.quantity").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists());
    }

    @Test
    void listsOrdersAndReturnsNotFoundForUnknownOrder() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(sampleOrder()));
        when(orderService.getOrder("missing")).thenThrow(new OrderNotFoundException("missing"));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value("order-123"));
        mockMvc.perform(get("/api/orders/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found: missing"));
    }

    @Test
    void returnsServiceUnavailableWhenKafkaPublishFails() throws Exception {
        when(orderService.createOrder(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new KafkaPublishException("Could not publish order event to Kafka", new IllegalStateException()));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Avery","productName":"Headphones","quantity":1,"price":10.00}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Could not publish order event to Kafka"));
    }

    private Order sampleOrder() {
        return new Order("order-123", "Avery Johnson", "Wireless Headphones", 2,
                new BigDecimal("79.95"), "CREATED", Instant.parse("2026-01-01T10:00:00Z"));
    }
}
