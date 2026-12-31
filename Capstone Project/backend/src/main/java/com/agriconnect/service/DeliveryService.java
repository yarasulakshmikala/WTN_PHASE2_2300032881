package com.agriconnect.service;

import com.agriconnect.dto.delivery.AddTrackingEventRequest;
import com.agriconnect.dto.delivery.AssignDeliveryRequest;
import com.agriconnect.dto.delivery.DeliveryDto;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.DeliveryStatus;
import com.agriconnect.entity.enums.NotificationType;
import com.agriconnect.entity.enums.OrderStatus;
import com.agriconnect.exception.ForbiddenException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.DeliveryRepository;
import com.agriconnect.repository.DeliveryTrackingEventRepository;
import com.agriconnect.repository.SellerOrderRepository;
import com.agriconnect.repository.UserRepository;
import com.agriconnect.util.OrderNumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryTrackingEventRepository eventRepository;
    private final SellerOrderRepository sellerOrderRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final NotificationService notificationService;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           DeliveryTrackingEventRepository eventRepository,
                           SellerOrderRepository sellerOrderRepository,
                           UserRepository userRepository,
                           OrderService orderService,
                           NotificationService notificationService) {
        this.deliveryRepository = deliveryRepository;
        this.eventRepository = eventRepository;
        this.sellerOrderRepository = sellerOrderRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public DeliveryDto trackByNumber(String trackingNumber) {
        Delivery delivery = deliveryRepository.findByTrackingNumber(trackingNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Tracking number not found."));
        return toDto(delivery);
    }

    @Transactional(readOnly = true)
    public DeliveryDto getBySellerOrder(Long userId, boolean isAdmin, Long sellerOrderId) {
        SellerOrder so = sellerOrderRepository.findById(sellerOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller order not found."));
        if (!isAdmin
                && !so.getFarmer().getUser().getId().equals(userId)
                && !so.getOrder().getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to view this delivery.");
        }
        Delivery delivery = deliveryRepository.findBySellerOrderId(sellerOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery record not found."));
        return toDto(delivery);
    }

    @Transactional
    public DeliveryDto assignTransport(Long userId, boolean isAdmin, Long sellerOrderId, AssignDeliveryRequest request) {
        SellerOrder so = sellerOrderRepository.findById(sellerOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller order not found."));
        if (!isAdmin && !so.getFarmer().getUser().getId().equals(userId)) {
            throw new ForbiddenException("Only the owning farmer or admin can assign delivery transport.");
        }

        Delivery delivery = deliveryRepository.findBySellerOrderId(sellerOrderId)
                .orElseGet(() -> {
                    Delivery d = new Delivery();
                    d.setSellerOrder(so);
                    d.setMockLogistics(true);
                    return d;
                });

        if (delivery.getTrackingNumber() == null || delivery.getTrackingNumber().isBlank()) {
            delivery.setTrackingNumber(OrderNumberGenerator.generateTrackingNumber());
        }
        delivery.setTransportPartner(request.getTransportPartner().trim());
        delivery.setVehicleNumber(request.getVehicleNumber());
        delivery.setDriverName(request.getDriverName());
        delivery.setDriverPhone(request.getDriverPhone());
        delivery.setEstimatedDeliveryDate(request.getEstimatedDeliveryDate() != null
                ? request.getEstimatedDeliveryDate() : LocalDate.now().plusDays(3));
        delivery.setDeliveryNotes(request.getDeliveryNotes());
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setMockLogistics(true);
        delivery.setDispatchedAt(Instant.now());
        delivery = deliveryRepository.save(delivery);

        User actor = userRepository.findById(userId).orElse(null);
        DeliveryTrackingEvent evt = new DeliveryTrackingEvent();
        evt.setDelivery(delivery);
        evt.setStatus(DeliveryStatus.ASSIGNED.name());
        evt.setLocation(so.getFarmer().getDistrict() + ", " + so.getFarmer().getState());
        evt.setDescription("Assigned to " + delivery.getTransportPartner()
                + " (Mock Tracking: " + delivery.getTrackingNumber() + ").");
        evt.setUpdatedBy(actor);
        eventRepository.save(evt);

        if (so.getStatus() == OrderStatus.PENDING || so.getStatus() == OrderStatus.CONFIRMED
                || so.getStatus() == OrderStatus.PROCESSING || so.getStatus() == OrderStatus.PACKED) {
            so.setStatus(OrderStatus.SHIPPED);
            sellerOrderRepository.save(so);
            orderService.syncMasterOrderStatus(so.getOrder());
        }

        notificationService.create(
                so.getOrder().getBuyer(),
                NotificationType.DELIVERY_UPDATE,
                "Shipment Dispatched",
                "Suborder " + so.getSellerOrderNumber() + " assigned to " + delivery.getTransportPartner()
                        + ". Tracking ID: " + delivery.getTrackingNumber(),
                "DELIVERY",
                delivery.getId()
        );

        return toDto(delivery);
    }

    @Transactional
    public DeliveryDto addTrackingEvent(Long userId, boolean isAdmin, Long deliveryId, AddTrackingEventRequest request) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery record not found."));
        SellerOrder so = delivery.getSellerOrder();
        if (!isAdmin && !so.getFarmer().getUser().getId().equals(userId)) {
            throw new ForbiddenException("Only the owning farmer or admin can update shipment tracking.");
        }

        delivery.setStatus(request.getStatus());
        delivery.setCurrentLocation(request.getLocation().trim());
        if (request.getStatus() == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(Instant.now());
            if (so.getStatus() != OrderStatus.DELIVERED) {
                so.setStatus(OrderStatus.DELIVERED);
                so.getFarmer().setTotalSales(so.getFarmer().getTotalSales().add(so.getTotalAmount()));
                sellerOrderRepository.save(so);
                orderService.syncMasterOrderStatus(so.getOrder());
            }
        } else if (request.getStatus() == DeliveryStatus.PICKED_UP
                || request.getStatus() == DeliveryStatus.IN_TRANSIT
                || request.getStatus() == DeliveryStatus.OUT_FOR_DELIVERY) {
            if (so.getStatus() != OrderStatus.SHIPPED && so.getStatus() != OrderStatus.DELIVERED) {
                so.setStatus(OrderStatus.SHIPPED);
                sellerOrderRepository.save(so);
                orderService.syncMasterOrderStatus(so.getOrder());
            }
        }
        deliveryRepository.save(delivery);

        User actor = userRepository.findById(userId).orElse(null);
        DeliveryTrackingEvent evt = new DeliveryTrackingEvent();
        evt.setDelivery(delivery);
        evt.setStatus(request.getStatus().name());
        evt.setLocation(request.getLocation().trim());
        evt.setDescription(request.getDescription().trim());
        evt.setUpdatedBy(actor);
        eventRepository.save(evt);

        notificationService.create(
                so.getOrder().getBuyer(),
                NotificationType.DELIVERY_UPDATE,
                "Delivery Update: " + request.getStatus().name().replace('_', ' '),
                so.getSellerOrderNumber() + " at " + request.getLocation() + " — " + request.getDescription(),
                "DELIVERY",
                delivery.getId()
        );

        return toDto(delivery);
    }

    private DeliveryDto toDto(Delivery d) {
        DeliveryDto dto = new DeliveryDto();
        dto.setId(d.getId());
        dto.setSellerOrderId(d.getSellerOrder().getId());
        dto.setSellerOrderNumber(d.getSellerOrder().getSellerOrderNumber());
        dto.setOrderNumber(d.getSellerOrder().getOrder().getOrderNumber());
        dto.setFarmName(d.getSellerOrder().getFarmer().getFarmName());
        dto.setTransportPartner(d.getTransportPartner());
        dto.setTrackingNumber(d.getTrackingNumber());
        dto.setVehicleNumber(d.getVehicleNumber());
        dto.setDriverName(d.getDriverName());
        dto.setDriverPhone(d.getDriverPhone());
        dto.setStatus(d.getStatus());
        dto.setEstimatedDeliveryDate(d.getEstimatedDeliveryDate());
        dto.setDispatchedAt(d.getDispatchedAt());
        dto.setDeliveredAt(d.getDeliveredAt());
        dto.setCurrentLocation(d.getCurrentLocation());
        dto.setDeliveryNotes(d.getDeliveryNotes());
        dto.setMockLogistics(d.isMockLogistics());
        List<DeliveryTrackingEvent> events = eventRepository.findByDeliveryIdOrderByEventTimeAscIdAsc(d.getId());
        dto.setEvents(events.stream().map(e -> {
            DeliveryDto.TrackingEventDto ed = new DeliveryDto.TrackingEventDto();
            ed.setId(e.getId());
            ed.setStatus(e.getStatus());
            ed.setLocation(e.getLocation());
            ed.setDescription(e.getDescription());
            ed.setEventTime(e.getEventTime());
            return ed;
        }).toList());
        return dto;
    }
}
