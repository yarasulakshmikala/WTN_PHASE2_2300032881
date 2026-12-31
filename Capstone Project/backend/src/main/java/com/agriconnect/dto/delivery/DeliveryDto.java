package com.agriconnect.dto.delivery;

import com.agriconnect.entity.enums.DeliveryStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class DeliveryDto {
    private Long id;
    private Long sellerOrderId;
    private String sellerOrderNumber;
    private String orderNumber;
    private String farmName;
    private String transportPartner;
    private String trackingNumber;
    private String vehicleNumber;
    private String driverName;
    private String driverPhone;
    private DeliveryStatus status;
    private LocalDate estimatedDeliveryDate;
    private Instant dispatchedAt;
    private Instant deliveredAt;
    private String currentLocation;
    private String deliveryNotes;
    private boolean mockLogistics;
    private List<TrackingEventDto> events;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSellerOrderId() { return sellerOrderId; }
    public void setSellerOrderId(Long sellerOrderId) { this.sellerOrderId = sellerOrderId; }
    public String getSellerOrderNumber() { return sellerOrderNumber; }
    public void setSellerOrderNumber(String sellerOrderNumber) { this.sellerOrderNumber = sellerOrderNumber; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getFarmName() { return farmName; }
    public void setFarmName(String farmName) { this.farmName = farmName; }
    public String getTransportPartner() { return transportPartner; }
    public void setTransportPartner(String transportPartner) { this.transportPartner = transportPartner; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public LocalDate getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }
    public Instant getDispatchedAt() { return dispatchedAt; }
    public void setDispatchedAt(Instant dispatchedAt) { this.dispatchedAt = dispatchedAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
    public String getDeliveryNotes() { return deliveryNotes; }
    public void setDeliveryNotes(String deliveryNotes) { this.deliveryNotes = deliveryNotes; }
    public boolean isMockLogistics() { return mockLogistics; }
    public void setMockLogistics(boolean mockLogistics) { this.mockLogistics = mockLogistics; }
    public List<TrackingEventDto> getEvents() { return events; }
    public void setEvents(List<TrackingEventDto> events) { this.events = events; }

    public static class TrackingEventDto {
        private Long id;
        private String status;
        private String location;
        private String description;
        private Instant eventTime;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Instant getEventTime() { return eventTime; }
        public void setEventTime(Instant eventTime) { this.eventTime = eventTime; }
    }
}
