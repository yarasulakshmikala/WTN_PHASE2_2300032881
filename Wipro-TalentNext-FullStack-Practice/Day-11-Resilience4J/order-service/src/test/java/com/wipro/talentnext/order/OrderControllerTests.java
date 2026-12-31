package com.wipro.talentnext.order;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.io.IOException;
import java.net.URI;
import org.springframework.http.HttpMethod;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "resilience.demo.enabled=true",
        "resilience.product.timeout=100ms"
})
@AutoConfigureMockMvc
class OrderControllerTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;
    @MockBean
    private ProductGateway productGateway;

    @BeforeEach
    void resetState() {
        orderRepository.deleteAll();
        reset(productGateway);
        circuitBreakerRegistry.circuitBreaker("productService").reset();
    }

    @Test
    void createsAndRetrievesAnOrderAfterProductLookup() throws Exception {
        when(productGateway.getProduct(7L, false)).thenReturn(CompletableFuture.completedFuture(product(7L)));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":7,\"quantity\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(7))
                .andExpect(jsonPath("$.productName").value("Keyboard"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.totalPrice").value(239.97))
                .andExpect(jsonPath("$.status").value("PLACED"));

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(get("/api/orders/product/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(7));
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        verify(productGateway, times(1)).getProduct(7L, false);
    }

    @Test
    void rejectsInvalidOrderWithoutCallingProductService() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":0,\"quantity\":-2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.productId").exists())
                .andExpect(jsonPath("$.fieldErrors.quantity").exists());
        verify(productGateway, never()).getProduct(anyLong(), eq(false));
    }

    @Test
    void rejectsQuantityAboveAvailableStock() throws Exception {
        when(productGateway.getProduct(7L, false)).thenReturn(CompletableFuture.completedFuture(product(7L)));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":7,\"quantity\":11}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("10 in stock")));
        org.junit.jupiter.api.Assertions.assertEquals(0, orderRepository.count());
    }

    @Test
    void returnsNotFoundForMissingProductWithoutRetryingClientError() throws Exception {
        WebClientResponseException missing = WebClientResponseException.create(
                404, "Not Found", HttpHeaders.EMPTY, new byte[0], StandardCharsets.UTF_8);
        when(productGateway.getProduct(999L, false))
                .thenReturn(CompletableFuture.failedFuture(missing));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":999,\"quantity\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("999")));
        verify(productGateway, times(1)).getProduct(999L, false);
        org.junit.jupiter.api.Assertions.assertEquals(0,
                orderRepository.count(), "A missing product must not create an order");
    }

    @Test
    void retriesTransientFailuresAndReturnsADegradedResponseWithoutSavingOrder() throws Exception {
        when(productGateway.getProduct(7L, false)).thenReturn(CompletableFuture.failedFuture(
                new WebClientRequestException(new IOException("service offline"), HttpMethod.GET,
                        URI.create("http://product-service/api/products/7"), HttpHeaders.EMPTY)));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":7,\"quantity\":1}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message", containsString("order was not placed")));
        verify(productGateway, times(3)).getProduct(7L, false);
        org.junit.jupiter.api.Assertions.assertEquals(0, orderRepository.count());
    }

    @Test
    void timesOutSlowProductLookupAndDoesNotSaveOrder() throws Exception {
        when(productGateway.getProduct(8L, false)).thenReturn(new CompletableFuture<>());

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":8,\"quantity\":1}"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.message", containsString("timeout")));
        org.junit.jupiter.api.Assertions.assertEquals(0, orderRepository.count());
    }

    @Test
    void opensCircuitAfterConfiguredFailureWindowAndRejectsCallsFast() throws Exception {
        when(productGateway.getProduct(7L, false)).thenReturn(CompletableFuture.failedFuture(
                new WebClientRequestException(new IOException("service offline"), HttpMethod.GET,
                        URI.create("http://product-service/api/products/7"), HttpHeaders.EMPTY)));
        for (int attempt = 0; attempt < 4; attempt++) {
            mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":7,\"quantity\":1}"))
                    .andExpect(status().isServiceUnavailable());
        }
        org.junit.jupiter.api.Assertions.assertEquals(CircuitBreaker.State.OPEN,
                circuitBreakerRegistry.circuitBreaker("productService").getState());
        mockMvc.perform(get("/api/orders/resilience-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.circuitBreakerState").value("OPEN"));
        verify(productGateway, times(12)).getProduct(7L, false);
    }

    @Test
    void demoFallbackIsControlledAndNeverPersistsAnOrder() throws Exception {
        mockMvc.perform(get("/api/orders/demo/fallback"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message", containsString("order was not placed")));
        verify(productGateway, times(3)).getProduct(Long.MAX_VALUE, true);
        org.junit.jupiter.api.Assertions.assertEquals(0, orderRepository.count());
    }

    @Test
    void reportsMissingOrder() throws Exception {
        mockMvc.perform(get("/api/orders/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order 404 was not found"));
    }

    private ProductResponse product(Long id) {
        return new ProductResponse(id, "Keyboard", "Mechanical keyboard",
                new BigDecimal("79.99"), 10);
    }
}
