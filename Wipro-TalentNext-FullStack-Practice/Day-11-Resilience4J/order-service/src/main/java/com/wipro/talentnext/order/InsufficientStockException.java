package com.wipro.talentnext.order;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId, Integer available, Integer requested) {
        super("Product " + productId + " has " + available + " in stock; " + requested + " requested");
    }
}
