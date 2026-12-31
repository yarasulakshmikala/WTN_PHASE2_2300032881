package com.agriconnect.dto.cart;

import com.agriconnect.entity.enums.UnitType;
import java.math.BigDecimal;
import java.util.List;

public class CartDto {
    private Long id;
    private List<CartItemDto> items;
    private int totalItemCount;
    private int sellerCount;
    private BigDecimal subtotal;
    private BigDecimal estimatedDeliveryCharge;
    private BigDecimal estimatedTotal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public List<CartItemDto> getItems() { return items; }
    public void setItems(List<CartItemDto> items) { this.items = items; }
    public int getTotalItemCount() { return totalItemCount; }
    public void setTotalItemCount(int totalItemCount) { this.totalItemCount = totalItemCount; }
    public int getSellerCount() { return sellerCount; }
    public void setSellerCount(int sellerCount) { this.sellerCount = sellerCount; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getEstimatedDeliveryCharge() { return estimatedDeliveryCharge; }
    public void setEstimatedDeliveryCharge(BigDecimal estimatedDeliveryCharge) { this.estimatedDeliveryCharge = estimatedDeliveryCharge; }
    public BigDecimal getEstimatedTotal() { return estimatedTotal; }
    public void setEstimatedTotal(BigDecimal estimatedTotal) { this.estimatedTotal = estimatedTotal; }

    public static class CartItemDto {
        private Long id;
        private Long productId;
        private String productName;
        private String primaryImageUrl;
        private Long farmerId;
        private String farmName;
        private UnitType unit;
        private BigDecimal unitPrice;
        private BigDecimal quantity;
        private BigDecimal minOrderQuantity;
        private BigDecimal availableStock;
        private boolean available;
        private BigDecimal lineTotal;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getPrimaryImageUrl() { return primaryImageUrl; }
        public void setPrimaryImageUrl(String primaryImageUrl) { this.primaryImageUrl = primaryImageUrl; }
        public Long getFarmerId() { return farmerId; }
        public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }
        public String getFarmName() { return farmName; }
        public void setFarmName(String farmName) { this.farmName = farmName; }
        public UnitType getUnit() { return unit; }
        public void setUnit(UnitType unit) { this.unit = unit; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
        public BigDecimal getMinOrderQuantity() { return minOrderQuantity; }
        public void setMinOrderQuantity(BigDecimal minOrderQuantity) { this.minOrderQuantity = minOrderQuantity; }
        public BigDecimal getAvailableStock() { return availableStock; }
        public void setAvailableStock(BigDecimal availableStock) { this.availableStock = availableStock; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        public BigDecimal getLineTotal() { return lineTotal; }
        public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    }
}
