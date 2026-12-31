package com.wipro.talentnext.order;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CompletableFuture;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

@Component
public class WebClientProductGateway implements ProductGateway {
    private final WebClient webClient;

    public WebClientProductGateway(WebClient.Builder productWebClientBuilder) {
        this.webClient = productWebClientBuilder.baseUrl("http://product-service").build();
    }

    @Override
    public CompletableFuture<ProductResponse> getProduct(Long productId, boolean simulateFailure) {
        if (simulateFailure) {
            return CompletableFuture.failedFuture(new WebClientRequestException(
                    new IOException("Controlled local resilience demonstration"),
                    HttpMethod.GET, URI.create("http://product-service/api/products/" + productId), HttpHeaders.EMPTY));
        }
        return webClient.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductResponse.class)
                .toFuture();
    }
}
