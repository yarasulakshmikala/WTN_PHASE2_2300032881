package com.agriconnect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.math.BigDecimal;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Cors cors = new Cors();
    private Upload upload = new Upload();
    private OrderConfig order = new OrderConfig();
    private PaymentConfig payment = new PaymentConfig();
    private ResetPassword resetPassword = new ResetPassword();

    public Cors getCors() { return cors; }
    public void setCors(Cors cors) { this.cors = cors; }

    public Upload getUpload() { return upload; }
    public void setUpload(Upload upload) { this.upload = upload; }

    public OrderConfig getOrder() { return order; }
    public void setOrder(OrderConfig order) { this.order = order; }

    public PaymentConfig getPayment() { return payment; }
    public void setPayment(PaymentConfig payment) { this.payment = payment; }

    public ResetPassword getResetPassword() { return resetPassword; }
    public void setResetPassword(ResetPassword resetPassword) { this.resetPassword = resetPassword; }

    public static class Cors {
        private String allowedOrigins = "http://localhost:5173";
        public String getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(String allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class Upload {
        private String dir = "./uploads";
        private long maxFileSizeBytes = 5242880L;
        public String getDir() { return dir; }
        public void setDir(String dir) { this.dir = dir; }
        public long getMaxFileSizeBytes() { return maxFileSizeBytes; }
        public void setMaxFileSizeBytes(long maxFileSizeBytes) { this.maxFileSizeBytes = maxFileSizeBytes; }
    }

    public static class OrderConfig {
        private BigDecimal deliveryChargePerSeller = new BigDecimal("40.00");
        private BigDecimal freeDeliveryThresholdPerSeller = new BigDecimal("1000.00");
        public BigDecimal getDeliveryChargePerSeller() { return deliveryChargePerSeller; }
        public void setDeliveryChargePerSeller(BigDecimal deliveryChargePerSeller) { this.deliveryChargePerSeller = deliveryChargePerSeller; }
        public BigDecimal getFreeDeliveryThresholdPerSeller() { return freeDeliveryThresholdPerSeller; }
        public void setFreeDeliveryThresholdPerSeller(BigDecimal freeDeliveryThresholdPerSeller) { this.freeDeliveryThresholdPerSeller = freeDeliveryThresholdPerSeller; }
    }

    public static class PaymentConfig {
        private String mode = "SIMULATED";
        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
    }

    public static class ResetPassword {
        private int tokenExpiryMinutes = 30;
        private String frontendBaseUrl = "http://localhost:5173";
        public int getTokenExpiryMinutes() { return tokenExpiryMinutes; }
        public void setTokenExpiryMinutes(int tokenExpiryMinutes) { this.tokenExpiryMinutes = tokenExpiryMinutes; }
        public String getFrontendBaseUrl() { return frontendBaseUrl; }
        public void setFrontendBaseUrl(String frontendBaseUrl) { this.frontendBaseUrl = frontendBaseUrl; }
    }
}
