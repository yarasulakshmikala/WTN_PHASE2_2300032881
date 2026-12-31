package com.wipro.talentnext.order;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long productId, Throwable cause) {
        super("Product " + productId + " was not found", cause);
    }
}
