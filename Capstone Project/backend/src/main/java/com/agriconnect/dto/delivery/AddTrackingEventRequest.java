package com.agriconnect.dto.delivery;

import com.agriconnect.entity.enums.DeliveryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddTrackingEventRequest {
    @NotNull(message = "Delivery status is required")
    private DeliveryStatus status;

    @NotBlank(message = "Location is required")
    @Size(max = 200)
    private String location;

    @NotBlank(message = "Event description is required")
    @Size(max = 400)
    private String description;

    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
