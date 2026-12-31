package com.agriconnect.dto.delivery;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class AssignDeliveryRequest {
    @NotBlank(message = "Transport partner is required")
    @Size(max = 120)
    private String transportPartner;

    @Size(max = 40)
    private String vehicleNumber;

    @Size(max = 100)
    private String driverName;

    @Size(max = 20)
    private String driverPhone;

    private LocalDate estimatedDeliveryDate;

    @Size(max = 500)
    private String deliveryNotes;

    public String getTransportPartner() { return transportPartner; }
    public void setTransportPartner(String transportPartner) { this.transportPartner = transportPartner; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
    public LocalDate getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }
    public String getDeliveryNotes() { return deliveryNotes; }
    public void setDeliveryNotes(String deliveryNotes) { this.deliveryNotes = deliveryNotes; }
}
