package com.wipro.talentnext.orders.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderCreatedEventJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void eventRoundTripsAsJson() throws Exception {
        OrderCreatedEvent event = new OrderCreatedEvent("event-1", "order-1", "Avery Johnson",
                "Wireless Headphones", 2, new BigDecimal("79.95"), "ORDER_CREATED",
                Instant.parse("2026-01-01T10:00:00Z"));

        String json = objectMapper.writeValueAsString(event);
        OrderCreatedEvent restored = objectMapper.readValue(json, OrderCreatedEvent.class);

        assertEquals(event, restored);
    }
}
