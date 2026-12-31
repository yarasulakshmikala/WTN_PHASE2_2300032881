package com.wipro.talentnext.order;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class ResilientProductLookup {
    private static final Logger log = LoggerFactory.getLogger(ResilientProductLookup.class);
    private final ProductGateway gateway;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final TimeLimiter timeLimiter;

    public ResilientProductLookup(ProductGateway gateway,
                                  CircuitBreakerRegistry circuitBreakers,
                                  RetryRegistry retries,
                                  TimeLimiterRegistry timeLimiters) {
        this.gateway = gateway;
        this.circuitBreaker = circuitBreakers.circuitBreaker("productService");
        this.retry = retries.retry("productService");
        this.timeLimiter = timeLimiters.timeLimiter("productService");
    }

    public ProductResponse getProduct(Long productId) {
        return getProduct(productId, false);
    }

    ProductResponse getProduct(Long productId, boolean simulateFailure) {
        Supplier<java.util.concurrent.CompletableFuture<ProductResponse>> asynchronousCall =
                () -> gateway.getProduct(productId, simulateFailure);
        Callable<ProductResponse> protectedCall = CircuitBreaker.decorateCallable(
                circuitBreaker,
                Retry.decorateCallable(retry,
                        () -> timeLimiter.executeFutureSupplier(asynchronousCall)));
        try {
            return protectedCall.call();
        } catch (Exception failure) {
            throw fallbackProductLookup(productId, failure);
        }
    }

    private RuntimeException fallbackProductLookup(Long productId, Exception failure) {
        Throwable cause = rootCause(failure);
        if (cause instanceof WebClientResponseException.NotFound
                || cause instanceof WebClientResponseException response
                && response.getStatusCode().value() == 404) {
            return new ProductNotFoundException(productId, cause);
        }
        if (cause instanceof TimeoutException || cause instanceof CancellationException) {
            return new DownstreamTimeoutException(
                    "Product service did not respond within the configured timeout", cause);
        }
        if (cause instanceof CallNotPermittedException) {
            return new DownstreamUnavailableException(
                    "Product service circuit breaker is open; order was not placed", cause);
        }
        log.warn("Product lookup failed for productId={} after resilience handling", productId, failure);
        return new DownstreamUnavailableException(
                "Product service is unavailable; order was not placed", cause);
    }

    private Throwable rootCause(Throwable failure) {
        Throwable cause = failure;
        while ((cause instanceof ExecutionException || cause instanceof CompletionException)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause;
    }
}
