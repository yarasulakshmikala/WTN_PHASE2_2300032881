package com.agriconnect.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class OrderNumberGenerator {
    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.BASIC_ISO_DATE;

    private OrderNumberGenerator() {}

    public static String generateOrderNumber() {
        return "ORD-" + LocalDate.now().format(DATE_FMT) + "-" + randomCode(6);
    }

    public static String generateSellerOrderNumber(String masterOrderNumber, int index) {
        return masterOrderNumber + "-S" + index;
    }

    public static String generatePaymentReference(boolean simulated) {
        String prefix = simulated ? "SIM-TXN-" : "TXN-";
        return prefix + LocalDate.now().format(DATE_FMT) + "-" + randomCode(8);
    }

    public static String generateTrackingNumber() {
        return "TRK-" + LocalDate.now().format(DATE_FMT) + "-" + randomCode(6);
    }

    private static String randomCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }
}
