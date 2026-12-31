package com.wipro.talentnext.order;

public class DownstreamTimeoutException extends RuntimeException {
    public DownstreamTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
