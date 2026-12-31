package com.agriconnect.dto.farmer;

import com.agriconnect.entity.enums.VerificationStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class FarmerDashboardDto {
    private String farmName;
    private VerificationStatus verificationStatus;
    private long totalProducts;
    private long availableProducts;
    private long totalOrders;
    private long pendingOrders;
    private long deliveredOrders;
    private BigDecimal totalRevenue;
    private BigDecimal activeSalesTotal;
    private BigDecimal avgRating;
    private int totalReviews;
    private List<Map<String, Object>> recentOrders;

    public String getFarmName() { return farmName; }
    public void setFarmName(String farmName) { this.farmName = farmName; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }
    public long getAvailableProducts() { return availableProducts; }
    public void setAvailableProducts(long availableProducts) { this.availableProducts = availableProducts; }
    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }
    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }
    public long getDeliveredOrders() { return deliveredOrders; }
    public void setDeliveredOrders(long deliveredOrders) { this.deliveredOrders = deliveredOrders; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public BigDecimal getActiveSalesTotal() { return activeSalesTotal; }
    public void setActiveSalesTotal(BigDecimal activeSalesTotal) { this.activeSalesTotal = activeSalesTotal; }
    public BigDecimal getAvgRating() { return avgRating; }
    public void setAvgRating(BigDecimal avgRating) { this.avgRating = avgRating; }
    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }
    public List<Map<String, Object>> getRecentOrders() { return recentOrders; }
    public void setRecentOrders(List<Map<String, Object>> recentOrders) { this.recentOrders = recentOrders; }
}
