package com.wipro.talentnext.notifications.exception;

public class NotificationNotFoundException extends RuntimeException {

    public NotificationNotFoundException(String orderId) {
        super("Notification not found for order: " + orderId);
    }
}
