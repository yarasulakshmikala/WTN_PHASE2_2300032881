package com.wipro.talentnext.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import static org.assertj.core.api.Assertions.assertThat;

class GatewayUnavailableFilterTest {
    @Test
    void downstreamFailureReturnsStructuredServiceUnavailableResponse() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/students").build());
        GatewayFilterChain failing = ignored -> Mono.error(new IllegalStateException("connection refused"));
        new GatewayUnavailableFilter().filter(exchange, failing).block();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
