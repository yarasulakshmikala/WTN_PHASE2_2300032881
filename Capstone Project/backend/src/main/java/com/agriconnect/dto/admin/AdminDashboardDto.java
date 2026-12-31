package com.agriconnect.dto.admin;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AdminDashboardDto {
    private long totalUsers;
    private long totalFarmers;
    private long totalBuyers;
    private long pendingFarmerVerifications;
    private long totalProducts;
    private long totalOrders;
    private long pendingOrders;
    private long openReports;
    private BigDecimal totalRevenue;
    private List<Map<String, Object>> categoryStats;
    private List<Map<String, Object>> orderStatusStats;
    private List<Map<String, Object>> recentOrders;
    private List<Map<String, Object>> recentPayments;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalFarmers() { return totalFarmers; }
    public void setTotalFarmers(long totalFarmers) { this.totalFarmers = totalFarmers; }
    public long getTotalBuyers() { return totalBuyers; }
    public void setTotalBuyers(long totalBuyers) { this.totalBuyers = totalBuyers; }
    public long getPendingFarmerVerifications() { return pendingFarmerVerifications; }
    public void setPendingFarmerVerifications(long pendingFarmerVerifications) { this.pendingFarmerVerifications = pendingFarmerVerifications; }
    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }
    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }
    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }
    public long getOpenReports() { return openReports; }
    public void setOpenReports(long openReports) { this.openReports = openReports; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public List<Map<String, Object>> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(List<Map<String, Object>> categoryStats) { this.categoryStats = categoryStats; }
    public List<Map<String, Object>> getOrderStatusStats() { return orderStatusStats; }
    public void setOrderStatusStats(List<Map<String, Object>> orderStatusStats) { this.orderStatusStats = orderStatusStats; }
    public List<Map<String, Object>> getRecentOrders() { return recentOrders; }
    public void setRecentOrders(List<Map<String, Object>> recentOrders) { this.recentOrders = recentOrders; }
    public List<Map<String, Object>> getRecentPayments() { return recentPayments; }
    public void setRecentPayments(List<Map<String, Object>> recentPayments) { this.recentPayments = recentPayments; }
}
