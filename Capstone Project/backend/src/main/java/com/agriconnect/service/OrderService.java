package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.order.CancelOrderRequest;
import com.agriconnect.dto.order.CheckoutRequest;
import com.agriconnect.dto.order.OrderDto;
import com.agriconnect.dto.order.UpdateOrderStatusRequest;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.*;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ForbiddenException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.mapper.OrderMapper;
import com.agriconnect.repository.*;
import com.agriconnect.util.OrderNumberGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class OrderService {

    private static final Set<OrderStatus> CANCELLABLE_STATUSES = Set.of(OrderStatus.PENDING, OrderStatus.CONFIRMED);

    private final OrderRepository orderRepository;
    private final SellerOrderRepository sellerOrderRepository;
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final FarmerProfileRepository farmerRepository;
    private final PaymentRepository paymentRepository;
    private final DeliveryRepository deliveryRepository;
    private final DeliveryTrackingEventRepository trackingEventRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public OrderService(OrderRepository orderRepository,
                        SellerOrderRepository sellerOrderRepository,
                        CartService cartService,
                        CartRepository cartRepository,
                        AddressRepository addressRepository,
                        ProductRepository productRepository,
                        FarmerProfileRepository farmerRepository,
                        PaymentRepository paymentRepository,
                        DeliveryRepository deliveryRepository,
                        DeliveryTrackingEventRepository trackingEventRepository,
                        UserRepository userRepository,
                        NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.sellerOrderRepository = sellerOrderRepository;
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.productRepository = productRepository;
        this.farmerRepository = farmerRepository;
        this.paymentRepository = paymentRepository;
        this.deliveryRepository = deliveryRepository;
        this.trackingEventRepository = trackingEventRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public OrderDto checkout(Long buyerId, CheckoutRequest request) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer not found."));
        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found."));
        Cart cart = cartService.getOrCreateCart(buyerId);
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your shopping cart is empty.");
        }

        // Group validated cart items by farmer so multi-farmer orders get separate SellerOrders
        Map<Long, List<CartItem>> byFarmer = new LinkedHashMap<>();
        for (CartItem ci : cart.getItems()) {
            Product product = productRepository.findById(ci.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product no longer exists."));
            cartService.validateQuantity(product, ci.getQuantity());
            byFarmer.computeIfAbsent(product.getFarmer().getId(), k -> new ArrayList<>()).add(ci);
        }

        Order order = new Order();
        String orderNumber = OrderNumberGenerator.generateOrderNumber();
        order.setOrderNumber(orderNumber);
        order.setBuyer(buyer);
        order.setDeliveryAddress(address);
        order.setShippingRecipientName(address.getRecipientName());
        order.setShippingPhone(address.getPhone());
        order.setShippingAddressLine1(address.getAddressLine1());
        order.setShippingAddressLine2(address.getAddressLine2());
        order.setShippingCityVillage(address.getVillageOrCity());
        order.setShippingDistrict(address.getDistrict());
        order.setShippingState(address.getState());
        order.setShippingPincode(address.getPincode());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus(request.getPaymentMethod() == PaymentMethod.COD
                ? PaymentStatus.UNPAID : PaymentStatus.PENDING);
        order.setOverallStatus(OrderStatus.PENDING);
        order.setNotes(request.getNotes());
        order.setSubtotalAmount(BigDecimal.ZERO);
        order.setDeliveryCharge(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setTotalAmount(BigDecimal.ZERO);
        order = orderRepository.save(order);

        BigDecimal masterSubtotal = BigDecimal.ZERO;
        BigDecimal masterDelivery = BigDecimal.ZERO;
        int sellerIdx = 1;

        for (Map.Entry<Long, List<CartItem>> entry : byFarmer.entrySet()) {
            FarmerProfile farmer = farmerRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Farmer not found."));

            SellerOrder so = new SellerOrder();
            so.setOrder(order);
            so.setFarmer(farmer);
            so.setSellerOrderNumber(OrderNumberGenerator.generateSellerOrderNumber(orderNumber, sellerIdx++));
            so.setStatus(OrderStatus.PENDING);
            so.setSubtotalAmount(BigDecimal.ZERO);
            so.setDeliveryCharge(BigDecimal.ZERO);
            so.setTotalAmount(BigDecimal.ZERO);

            BigDecimal sellerSubtotal = BigDecimal.ZERO;
            for (CartItem ci : entry.getValue()) {
                Product product = ci.getProduct();
                BigDecimal qty = ci.getQuantity();
                // Decrement stock safely inside transaction (@Version optimistic lock guards races)
                BigDecimal remaining = product.getQuantityAvailable().subtract(qty);
                if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                    throw new BadRequestException("Insufficient stock for '" + product.getName() + "'.");
                }
                product.setQuantityAvailable(remaining);
                product.setTotalSold(product.getTotalSold().add(qty));
                if (remaining.compareTo(BigDecimal.ZERO) == 0) {
                    product.setAvailable(false);
                }
                productRepository.save(product);

                BigDecimal lineTotal = product.getPricePerUnit().multiply(qty).setScale(2, RoundingMode.HALF_UP);
                sellerSubtotal = sellerSubtotal.add(lineTotal);

                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setSellerOrder(so);
                oi.setProduct(product);
                oi.setFarmer(farmer);
                oi.setProductNameSnapshot(product.getName());
                oi.setCropVarietySnapshot(product.getCropVariety());
                oi.setUnitSnapshot(product.getUnit().name());
                oi.setUnitPriceSnapshot(product.getPricePerUnit());
                oi.setQuantity(qty);
                oi.setLineTotal(lineTotal);
                so.getItems().add(oi);
                order.getItems().add(oi);
            }

            BigDecimal sellerDelivery = cartService.calculateDeliveryChargeForSeller(sellerSubtotal);
            so.setSubtotalAmount(sellerSubtotal.setScale(2, RoundingMode.HALF_UP));
            so.setDeliveryCharge(sellerDelivery);
            so.setTotalAmount(sellerSubtotal.add(sellerDelivery).setScale(2, RoundingMode.HALF_UP));
            order.getSellerOrders().add(so);

            masterSubtotal = masterSubtotal.add(sellerSubtotal);
            masterDelivery = masterDelivery.add(sellerDelivery);
        }

        order.setSubtotalAmount(masterSubtotal.setScale(2, RoundingMode.HALF_UP));
        order.setDeliveryCharge(masterDelivery.setScale(2, RoundingMode.HALF_UP));
        order.setTotalAmount(masterSubtotal.add(masterDelivery).setScale(2, RoundingMode.HALF_UP));
        order = orderRepository.save(order);

        // Create initial Delivery record & timeline entry for every SellerOrder
        for (SellerOrder so : order.getSellerOrders()) {
            Delivery delivery = new Delivery();
            delivery.setSellerOrder(so);
            delivery.setStatus(DeliveryStatus.PENDING_ASSIGNMENT);
            delivery.setMockLogistics(true);
            delivery.setCurrentLocation(so.getFarmer().getDistrict() + ", " + so.getFarmer().getState());
            delivery = deliveryRepository.save(delivery);

            DeliveryTrackingEvent event = new DeliveryTrackingEvent();
            event.setDelivery(delivery);
            event.setStatus(DeliveryStatus.PENDING_ASSIGNMENT.name());
            event.setLocation(so.getFarmer().getDistrict() + ", " + so.getFarmer().getState());
            event.setDescription("Order received by " + so.getFarmer().getFarmName() + ". Awaiting dispatch assignment.");
            event.setUpdatedBy(buyer);
            trackingEventRepository.save(event);

            notificationService.create(
                    so.getFarmer().getUser(),
                    NotificationType.ORDER_NEW,
                    "New Order Received",
                    "You received suborder " + so.getSellerOrderNumber() + " worth ₹" + so.getTotalAmount() + ".",
                    "SELLER_ORDER",
                    so.getId()
            );
        }

        // Create initial Payment record (never stores card/CVV details)
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(request.getPaymentMethod());
        boolean isSimulated = request.getPaymentMethod() == PaymentMethod.ONLINE_SIMULATED;
        payment.setProvider(isSimulated ? "SIMULATED_GATEWAY" : "COD");
        payment.setSimulated(isSimulated);
        payment.setTransactionReference(OrderNumberGenerator.generatePaymentReference(isSimulated));
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency("INR");
        payment.setStatus(isSimulated ? PaymentStatus.PENDING : PaymentStatus.UNPAID);
        payment.setRawSummary(isSimulated
                ? "Simulated online payment initiated (demo only; no real funds processed)."
                : "Cash on Delivery selected.");
        paymentRepository.save(payment);

        // Clear buyer's cart
        cart.getItems().clear();
        cartRepository.save(cart);

        notificationService.create(
                buyer,
                NotificationType.ORDER_CONFIRMED,
                "Order Placed Successfully",
                "Your order " + order.getOrderNumber() + " for ₹" + order.getTotalAmount() + " has been placed.",
                "ORDER",
                order.getId()
        );

        return OrderMapper.toDto(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderDto> getMyOrders(Long buyerId, int page, int size) {
        Page<Order> orders = orderRepository.findByBuyerIdOrderByCreatedAtDesc(
                buyerId, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)));
        return PageResponse.from(orders, OrderMapper::toDto);
    }

    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long userId, boolean isAdmin, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (!isAdmin && !order.getBuyer().getId().equals(userId)) {
            boolean isInvolvedFarmer = order.getSellerOrders().stream()
                    .anyMatch(so -> so.getFarmer().getUser().getId().equals(userId));
            if (!isInvolvedFarmer) {
                throw new ForbiddenException("You do not have permission to view this order.");
            }
        }
        return OrderMapper.toDto(order);
    }

    @Transactional
    public OrderDto cancelOrder(Long userId, boolean isAdmin, Long orderId, CancelOrderRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (!isAdmin && !order.getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You can only cancel your own orders.");
        }
        if (order.getOverallStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order is already cancelled.");
        }
        if (!CANCELLABLE_STATUSES.contains(order.getOverallStatus())) {
            throw new BadRequestException("Orders in status " + order.getOverallStatus() + " can no longer be cancelled.");
        }

        String reason = (request != null && request.getReason() != null && !request.getReason().isBlank())
                ? request.getReason().trim() : "Cancelled by buyer";
        Instant now = Instant.now();

        for (SellerOrder so : order.getSellerOrders()) {
            if (so.getStatus() != OrderStatus.CANCELLED) {
                so.setStatus(OrderStatus.CANCELLED);
                so.setCancelledReason(reason);
                so.setCancelledAt(now);
                restoreStockForSellerOrder(so);

                if (so.getDelivery() != null) {
                    so.getDelivery().setStatus(DeliveryStatus.CANCELLED);
                    deliveryRepository.save(so.getDelivery());
                }

                notificationService.create(
                        so.getFarmer().getUser(),
                        NotificationType.ORDER_STATUS,
                        "Order Cancelled",
                        "Suborder " + so.getSellerOrderNumber() + " was cancelled. Stock has been restored.",
                        "SELLER_ORDER",
                        so.getId()
                );
            }
        }

        order.setOverallStatus(OrderStatus.CANCELLED);
        order.setCancelledReason(reason);
        order.setCancelledAt(now);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUND_PENDING);
        }
        orderRepository.save(order);

        notificationService.create(
                order.getBuyer(),
                NotificationType.ORDER_STATUS,
                "Order Cancelled",
                "Your order " + order.getOrderNumber() + " has been cancelled.",
                "ORDER",
                order.getId()
        );

        return OrderMapper.toDto(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderDto.SellerOrderDto> getFarmerSellerOrders(Long userId, OrderStatus status, int page, int size) {
        FarmerProfile farmer = farmerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found."));
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<SellerOrder> result = (status == null)
                ? sellerOrderRepository.findByFarmerIdOrderByCreatedAtDesc(farmer.getId(), pr)
                : sellerOrderRepository.findByFarmerIdAndStatusOrderByCreatedAtDesc(farmer.getId(), status, pr);
        return PageResponse.from(result, OrderMapper::toSellerOrderDto);
    }

    @Transactional(readOnly = true)
    public OrderDto.SellerOrderDto getSellerOrderById(Long userId, boolean isAdmin, Long sellerOrderId) {
        SellerOrder so = sellerOrderRepository.findById(sellerOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller order not found."));
        if (!isAdmin
                && !so.getFarmer().getUser().getId().equals(userId)
                && !so.getOrder().getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to view this seller order.");
        }
        return OrderMapper.toSellerOrderDto(so);
    }

    @Transactional
    public OrderDto.SellerOrderDto updateSellerOrderStatus(Long userId, boolean isAdmin,
                                                           Long sellerOrderId, UpdateOrderStatusRequest request) {
        SellerOrder so = sellerOrderRepository.findById(sellerOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller order not found."));
        if (!isAdmin && !so.getFarmer().getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only update orders belonging to your farm.");
        }

        OrderStatus current = so.getStatus();
        OrderStatus next = request.getStatus();
        if (current == OrderStatus.CANCELLED || current == OrderStatus.DELIVERED) {
            throw new BadRequestException("Cannot change status from terminal state " + current + ".");
        }
        if (current == next) {
            return OrderMapper.toSellerOrderDto(so);
        }

        so.setStatus(next);
        if (request.getNotes() != null && !request.getNotes().isBlank()) {
            so.setNotes(request.getNotes().trim());
        }

        if (next == OrderStatus.CANCELLED) {
            so.setCancelledAt(Instant.now());
            so.setCancelledReason(request.getNotes() != null ? request.getNotes() : "Cancelled by seller");
            restoreStockForSellerOrder(so);
            if (so.getDelivery() != null) {
                so.getDelivery().setStatus(DeliveryStatus.CANCELLED);
                deliveryRepository.save(so.getDelivery());
            }
        } else if (next == OrderStatus.DELIVERED) {
            FarmerProfile farmer = so.getFarmer();
            farmer.setTotalSales(farmer.getTotalSales().add(so.getTotalAmount()));
            farmerRepository.save(farmer);
            if (so.getDelivery() != null && so.getDelivery().getStatus() != DeliveryStatus.DELIVERED) {
                so.getDelivery().setStatus(DeliveryStatus.DELIVERED);
                so.getDelivery().setDeliveredAt(Instant.now());
                deliveryRepository.save(so.getDelivery());
            }
        }

        sellerOrderRepository.save(so);
        syncMasterOrderStatus(so.getOrder());

        notificationService.create(
                so.getOrder().getBuyer(),
                NotificationType.ORDER_STATUS,
                "Order Status Updated",
                "Suborder " + so.getSellerOrderNumber() + " from " + so.getFarmer().getFarmName()
                        + " is now " + next.name() + ".",
                "ORDER",
                so.getOrder().getId()
        );

        return OrderMapper.toSellerOrderDto(so);
    }

    public void syncMasterOrderStatus(Order order) {
        List<SellerOrder> suborders = sellerOrderRepository.findByOrderId(order.getId());
        if (suborders.isEmpty()) return;

        boolean allCancelled = suborders.stream().allMatch(s -> s.getStatus() == OrderStatus.CANCELLED);
        List<SellerOrder> active = suborders.stream().filter(s -> s.getStatus() != OrderStatus.CANCELLED).toList();

        if (allCancelled) {
            order.setOverallStatus(OrderStatus.CANCELLED);
        } else if (active.stream().allMatch(s -> s.getStatus() == OrderStatus.DELIVERED)) {
            order.setOverallStatus(OrderStatus.DELIVERED);
            if (order.getPaymentMethod() == PaymentMethod.COD && order.getPaymentStatus() == PaymentStatus.UNPAID) {
                order.setPaymentStatus(PaymentStatus.PAID);
            }
        } else if (active.stream().anyMatch(s -> s.getStatus() == OrderStatus.SHIPPED || s.getStatus() == OrderStatus.DELIVERED)) {
            order.setOverallStatus(OrderStatus.SHIPPED);
        } else if (active.stream().anyMatch(s -> s.getStatus() == OrderStatus.PACKED)) {
            order.setOverallStatus(OrderStatus.PACKED);
        } else if (active.stream().anyMatch(s -> s.getStatus() == OrderStatus.PROCESSING)) {
            order.setOverallStatus(OrderStatus.PROCESSING);
        } else if (active.stream().anyMatch(s -> s.getStatus() == OrderStatus.CONFIRMED)) {
            order.setOverallStatus(OrderStatus.CONFIRMED);
        } else {
            order.setOverallStatus(OrderStatus.PENDING);
        }
        orderRepository.save(order);
    }

    private void restoreStockForSellerOrder(SellerOrder so) {
        for (OrderItem oi : so.getItems()) {
            Product product = oi.getProduct();
            product.setQuantityAvailable(product.getQuantityAvailable().add(oi.getQuantity()));
            BigDecimal newSold = product.getTotalSold().subtract(oi.getQuantity());
            product.setTotalSold(newSold.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newSold);
            if (product.getQuantityAvailable().compareTo(BigDecimal.ZERO) > 0
                    && product.getModerationStatus() == ModerationStatus.ACTIVE) {
                product.setAvailable(true);
            }
            productRepository.save(product);
        }
    }
}
