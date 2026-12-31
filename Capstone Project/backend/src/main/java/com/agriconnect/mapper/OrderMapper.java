package com.agriconnect.mapper;

import com.agriconnect.dto.order.OrderDto;
import com.agriconnect.entity.Delivery;
import com.agriconnect.entity.Order;
import com.agriconnect.entity.OrderItem;
import com.agriconnect.entity.SellerOrder;

public final class OrderMapper {
    private OrderMapper() {}

    public static OrderDto toDto(Order o) {
        OrderDto dto = new OrderDto();
        dto.setId(o.getId());
        dto.setOrderNumber(o.getOrderNumber());
        dto.setBuyerId(o.getBuyer().getId());
        dto.setBuyerName(o.getBuyer().getFullName());
        dto.setBuyerEmail(o.getBuyer().getEmail());
        dto.setShippingRecipientName(o.getShippingRecipientName());
        dto.setShippingPhone(o.getShippingPhone());
        dto.setShippingAddressLine1(o.getShippingAddressLine1());
        dto.setShippingAddressLine2(o.getShippingAddressLine2());
        dto.setShippingCityVillage(o.getShippingCityVillage());
        dto.setShippingDistrict(o.getShippingDistrict());
        dto.setShippingState(o.getShippingState());
        dto.setShippingPincode(o.getShippingPincode());
        dto.setSubtotalAmount(o.getSubtotalAmount());
        dto.setDeliveryCharge(o.getDeliveryCharge());
        dto.setDiscountAmount(o.getDiscountAmount());
        dto.setTotalAmount(o.getTotalAmount());
        dto.setOverallStatus(o.getOverallStatus());
        dto.setPaymentMethod(o.getPaymentMethod());
        dto.setPaymentStatus(o.getPaymentStatus());
        dto.setNotes(o.getNotes());
        dto.setCancelledReason(o.getCancelledReason());
        dto.setCancelledAt(o.getCancelledAt());
        dto.setSellerOrders(o.getSellerOrders().stream().map(OrderMapper::toSellerOrderDto).toList());
        dto.setItems(o.getItems().stream().map(OrderMapper::toItemDto).toList());
        dto.setCreatedAt(o.getCreatedAt());
        dto.setUpdatedAt(o.getUpdatedAt());
        return dto;
    }

    public static OrderDto.SellerOrderDto toSellerOrderDto(SellerOrder so) {
        OrderDto.SellerOrderDto dto = new OrderDto.SellerOrderDto();
        dto.setId(so.getId());
        dto.setSellerOrderNumber(so.getSellerOrderNumber());
        dto.setOrderId(so.getOrder().getId());
        dto.setOrderNumber(so.getOrder().getOrderNumber());
        dto.setBuyerName(so.getOrder().getBuyer().getFullName());
        dto.setShippingCityVillage(so.getOrder().getShippingCityVillage());
        dto.setShippingDistrict(so.getOrder().getShippingDistrict());
        dto.setShippingState(so.getOrder().getShippingState());
        dto.setShippingPincode(so.getOrder().getShippingPincode());
        dto.setFarmerId(so.getFarmer().getId());
        dto.setFarmName(so.getFarmer().getFarmName());
        dto.setSubtotalAmount(so.getSubtotalAmount());
        dto.setDeliveryCharge(so.getDeliveryCharge());
        dto.setTotalAmount(so.getTotalAmount());
        dto.setStatus(so.getStatus());
        dto.setPaymentMethod(so.getOrder().getPaymentMethod());
        dto.setPaymentStatus(so.getOrder().getPaymentStatus());
        dto.setNotes(so.getNotes());
        Delivery d = so.getDelivery();
        if (d != null) {
            dto.setTrackingNumber(d.getTrackingNumber());
            dto.setDeliveryStatus(d.getStatus());
            dto.setTransportPartner(d.getTransportPartner());
            dto.setEstimatedDeliveryDate(d.getEstimatedDeliveryDate());
        }
        dto.setItems(so.getItems().stream().map(OrderMapper::toItemDto).toList());
        dto.setCreatedAt(so.getCreatedAt());
        dto.setUpdatedAt(so.getUpdatedAt());
        return dto;
    }

    public static OrderDto.OrderItemDto toItemDto(OrderItem oi) {
        OrderDto.OrderItemDto dto = new OrderDto.OrderItemDto();
        dto.setId(oi.getId());
        dto.setProductId(oi.getProduct().getId());
        dto.setProductNameSnapshot(oi.getProductNameSnapshot());
        dto.setCropVarietySnapshot(oi.getCropVarietySnapshot());
        dto.setUnitSnapshot(oi.getUnitSnapshot());
        dto.setUnitPriceSnapshot(oi.getUnitPriceSnapshot());
        dto.setQuantity(oi.getQuantity());
        dto.setLineTotal(oi.getLineTotal());
        dto.setFarmerId(oi.getFarmer().getId());
        dto.setFarmName(oi.getFarmer().getFarmName());
        return dto;
    }
}
