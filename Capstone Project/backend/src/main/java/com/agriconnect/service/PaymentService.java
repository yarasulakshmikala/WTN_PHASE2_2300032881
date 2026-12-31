package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.payment.PaymentDto;
import com.agriconnect.dto.payment.VerifyPaymentRequest;
import com.agriconnect.entity.Order;
import com.agriconnect.entity.Payment;
import com.agriconnect.entity.enums.NotificationType;
import com.agriconnect.entity.enums.OrderStatus;
import com.agriconnect.entity.enums.PaymentMethod;
import com.agriconnect.entity.enums.PaymentStatus;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ForbiddenException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.OrderRepository;
import com.agriconnect.repository.PaymentRepository;
import com.agriconnect.util.OrderNumberGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          NotificationService notificationService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PaymentDto initiatePayment(Long userId, boolean isAdmin, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (!isAdmin && !order.getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You can only pay for your own orders.");
        }
        if (order.getOverallStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot initiate payment for a cancelled order.");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("This order is already paid.");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(PaymentMethod.ONLINE_SIMULATED);
        payment.setProvider("SIMULATED_GATEWAY");
        payment.setSimulated(true);
        payment.setTransactionReference(OrderNumberGenerator.generatePaymentReference(true));
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency("INR");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setRawSummary("Simulated payment attempt initiated (demo mode; no real money processed).");
        payment = paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.PENDING);
        orderRepository.save(order);

        return toDto(payment);
    }

    @Transactional
    public PaymentDto verifySimulatedPayment(Long userId, boolean isAdmin, Long paymentId, VerifyPaymentRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found."));
        Order order = payment.getOrder();
        if (!isAdmin && !order.getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You cannot modify another buyer's payment.");
        }
        if (payment.getStatus() == PaymentStatus.PAID) {
            return toDto(payment);
        }

        if (Boolean.TRUE.equals(request.getSimulateSuccess())) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setPaidAt(Instant.now());
            payment.setFailureReason(null);
            payment.setRawSummary("Simulated online payment confirmed (DEMO ONLY — no real funds charged).");
            order.setPaymentStatus(PaymentStatus.PAID);
            if (order.getOverallStatus() == OrderStatus.PENDING) {
                order.setOverallStatus(OrderStatus.CONFIRMED);
            }
            notificationService.create(
                    order.getBuyer(),
                    NotificationType.PAYMENT_CONFIRMED,
                    "Simulated Payment Confirmed",
                    "Demo payment " + payment.getTransactionReference() + " for order " + order.getOrderNumber()
                            + " succeeded (₹" + payment.getAmount() + ").",
                    "ORDER",
                    order.getId()
            );
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(request.getFailureReason() != null && !request.getFailureReason().isBlank()
                    ? request.getFailureReason().trim() : "Simulated payment declined by demo gateway.");
            payment.setRawSummary("Simulated payment failed (DEMO ONLY).");
            order.setPaymentStatus(PaymentStatus.FAILED);
            notificationService.create(
                    order.getBuyer(),
                    NotificationType.PAYMENT_FAILED,
                    "Payment Failed",
                    "Simulated payment " + payment.getTransactionReference() + " for order " + order.getOrderNumber()
                            + " failed. You may retry from your order details page.",
                    "ORDER",
                    order.getId()
            );
        }

        paymentRepository.save(payment);
        orderRepository.save(order);
        return toDto(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getOrderPayments(Long userId, boolean isAdmin, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (!isAdmin && !order.getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to view payments for this order.");
        }
        return paymentRepository.findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentDto> getMyPayments(Long buyerId, int page, int size) {
        Page<Payment> payments = paymentRepository.findByOrderBuyerIdOrderByCreatedAtDesc(
                buyerId, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)));
        return PageResponse.from(payments, this::toDto);
    }

    public PaymentDto toDto(Payment p) {
        PaymentDto dto = new PaymentDto();
        dto.setId(p.getId());
        dto.setOrderId(p.getOrder().getId());
        dto.setOrderNumber(p.getOrder().getOrderNumber());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setProvider(p.getProvider());
        dto.setTransactionReference(p.getTransactionReference());
        dto.setAmount(p.getAmount());
        dto.setCurrency(p.getCurrency());
        dto.setStatus(p.getStatus());
        dto.setFailureReason(p.getFailureReason());
        dto.setSimulated(p.isSimulated());
        dto.setRawSummary(p.getRawSummary());
        dto.setPaidAt(p.getPaidAt());
        dto.setRefundedAt(p.getRefundedAt());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }
}
