package com.example.apigateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayLoggingAndErrorFilterTest {
    @Test
    void convertsDownstreamRoutingErrorsIntoStructured503Response() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/departments/10").build());
        GatewayLoggingAndErrorFilter filter = new GatewayLoggingAndErrorFilter();

        filter.filter(exchange, ignored -> Mono.error(new IllegalStateException("no service instance"))).block();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exchange.getResponse().getStatusCode());
        assertEquals("application/json", exchange.getResponse().getHeaders().getContentType().toString());
    }
}
