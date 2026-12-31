package com.wipro.talentnext.order;

import java.util.concurrent.CompletableFuture;

public interface ProductGateway {
    CompletableFuture<ProductResponse> getProduct(Long productId, boolean simulateFailure);
}
