package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.dto.delivery.AddTrackingEventRequest;
import com.agriconnect.dto.delivery.AssignDeliveryRequest;
import com.agriconnect.dto.delivery.DeliveryDto;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/deliveries")
@Tag(name = "Deliveries & Logistics", description = "Shipment assignment and tracking timeline (mock logistics)")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/track/{trackingNumber}")
    @Operation(summary = "Track a shipment publicly by tracking number")
    public ApiResponse<DeliveryDto> track(@PathVariable String trackingNumber) {
        return ApiResponse.ok(deliveryService.trackByNumber(trackingNumber));
    }

    @GetMapping("/seller-order/{sellerOrderId}")
    @Operation(summary = "Get delivery details for a seller suborder")
    public ApiResponse<DeliveryDto> getBySellerOrder(@PathVariable Long sellerOrderId) {
        return ApiResponse.ok(deliveryService.getBySellerOrder(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), sellerOrderId));
    }

    @PostMapping("/seller-order/{sellerOrderId}/assign")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Assign transport partner & generate tracking number")
    public ApiResponse<DeliveryDto> assign(@PathVariable Long sellerOrderId,
                                           @Valid @RequestBody AssignDeliveryRequest request) {
        return ApiResponse.ok("Delivery assigned and order marked shipped.",
                deliveryService.assignTransport(
                        SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), sellerOrderId, request));
    }

    @PostMapping("/{deliveryId}/events")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Append a tracking timeline update")
    public ApiResponse<DeliveryDto> addEvent(@PathVariable Long deliveryId,
                                             @Valid @RequestBody AddTrackingEventRequest request) {
        return ApiResponse.ok("Tracking update recorded.",
                deliveryService.addTrackingEvent(
                        SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), deliveryId, request));
    }
}
