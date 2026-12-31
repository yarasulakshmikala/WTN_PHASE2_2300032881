package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
public class GatewayLoggingAndErrorFilter implements GlobalFilter, Ordered {
    private static final Logger logger = LoggerFactory.getLogger(GatewayLoggingAndErrorFilter.class);
    private static final byte[] SERVICE_UNAVAILABLE_BODY = """
            {"status":503,"error":"Service Unavailable","message":"A downstream service is unavailable."}
            """.getBytes(StandardCharsets.UTF_8);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        logger.info("Gateway request: method={}, path={}",
                exchange.getRequest().getMethod(), exchange.getRequest().getURI().getRawPath());

        return chain.filter(exchange)
                .doOnError(error -> logger.error("Gateway routing failed for {} {}",
                        exchange.getRequest().getMethod(), exchange.getRequest().getURI().getRawPath(), error))
                .onErrorResume(error -> {
                    if (exchange.getResponse().isCommitted()) {
                        return Mono.error(error);
                    }
                    exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    DataBuffer body = exchange.getResponse().bufferFactory().wrap(SERVICE_UNAVAILABLE_BODY);
                    return exchange.getResponse().writeWith(Mono.just(body));
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
