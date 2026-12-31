package com.wipro.talentnext.notifications.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderCreatedEventJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void consumerEventDtoReadsProducerJson() throws Exception {
        String json = """
                {
                  "eventId":"event-1",
                  "orderId":"order-1",
                  "customerName":"Avery Johnson",
                  "productName":"Wireless Headphones",
                  "quantity":2,
                  "price":79.95,
                  "eventType":"ORDER_CREATED",
                  "timestamp":"2026-01-01T10:00:00Z"
                }
                """;

        OrderCreatedEvent event = objectMapper.readValue(json, OrderCreatedEvent.class);

        assertEquals("order-1", event.orderId());
        assertEquals(new BigDecimal("79.95"), event.price());
        assertEquals(Instant.parse("2026-01-01T10:00:00Z"), event.timestamp());
    }
}
