package com.wipro.talentnext.order;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository repository;
    private final ResilientProductLookup productLookup;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public OrderService(OrderRepository repository, ResilientProductLookup productLookup,
                        CircuitBreakerRegistry circuitBreakers, RetryRegistry retries) {
        this.repository = repository;
        this.productLookup = productLookup;
        this.circuitBreaker = circuitBreakers.circuitBreaker("productService");
        this.retry = retries.retry("productService");
    }

    public OrderResponse create(OrderRequest request) {
        return create(request, false);
    }

    OrderResponse create(OrderRequest request, boolean simulateFailure) {
        ProductResponse product = productLookup.getProduct(request.productId(), simulateFailure);
        if (product.stock() < request.quantity()) {
            throw new InsufficientStockException(product.id(), product.stock(), request.quantity());
        }
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(request.quantity()));
        return OrderResponse.from(repository.save(
                new Order(product.id(), product.name(), request.quantity(), total)));
    }

    public List<OrderResponse> findAll() {
        return repository.findAll().stream().map(OrderResponse::from).toList();
    }

    public OrderResponse findById(Long id) {
        return repository.findById(id).map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<OrderResponse> findByProductId(Long productId) {
        return repository.findByProductId(productId).stream().map(OrderResponse::from).toList();
    }

    public ResilienceStatus resilienceStatus() {
        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();
        return new ResilienceStatus(circuitBreaker.getState().name(), metrics.getFailureRate(),
                metrics.getNumberOfBufferedCalls(), metrics.getNumberOfFailedCalls(),
                retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt());
    }

    public record ResilienceStatus(String circuitBreakerState, float failureRate,
                                   int bufferedCalls, int failedCalls, long retryAttempts) {
    }
}
