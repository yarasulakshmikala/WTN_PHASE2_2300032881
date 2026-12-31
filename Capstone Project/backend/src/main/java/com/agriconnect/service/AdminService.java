package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.admin.AdminDashboardDto;
import com.agriconnect.dto.auth.UserSummaryDto;
import com.agriconnect.dto.farmer.FarmerProfileDto;
import com.agriconnect.dto.order.OrderDto;
import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.dto.review.ReviewDto;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.*;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.mapper.OrderMapper;
import com.agriconnect.mapper.ProductMapper;
import com.agriconnect.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;
    private final ProductReportRepository reportRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final AuthService authService;
    private final FarmerService farmerService;
    private final ReviewService reviewService;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        FarmerProfileRepository farmerRepository,
                        ProductRepository productRepository,
                        OrderRepository orderRepository,
                        PaymentRepository paymentRepository,
                        ReviewRepository reviewRepository,
                        ProductReportRepository reportRepository,
                        ContactMessageRepository contactMessageRepository,
                        AuthService authService,
                        FarmerService farmerService,
                        ReviewService reviewService,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.farmerRepository = farmerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.reviewRepository = reviewRepository;
        this.reportRepository = reportRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.authService = authService;
        this.farmerService = farmerService;
        this.reviewService = reviewService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboard() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.count());
        dto.setTotalFarmers(userRepository.countByRole(Role.FARMER));
        dto.setTotalBuyers(userRepository.countByRole(Role.BUYER));
        dto.setPendingFarmerVerifications(farmerRepository.countByVerificationStatus(VerificationStatus.PENDING));
        dto.setTotalProducts(productRepository.count());
        dto.setTotalOrders(orderRepository.count());
        dto.setPendingOrders(orderRepository.countByOverallStatus(OrderStatus.PENDING));
        dto.setOpenReports(reportRepository.countByStatus(ReportStatus.OPEN));
        BigDecimal rev = orderRepository.sumCompletedRevenue();
        dto.setTotalRevenue(rev == null ? BigDecimal.ZERO : rev);

        List<Map<String, Object>> catStats = productRepository.countProductsByCategory().stream()
                .map(row -> Map.<String, Object>of("category", String.valueOf(row[0]), "count", row[1]))
                .toList();
        dto.setCategoryStats(catStats);

        List<Map<String, Object>> statusStats = orderRepository.countOrdersByStatus().stream()
                .map(row -> Map.<String, Object>of("status", String.valueOf(row[0]), "count", row[1]))
                .toList();
        dto.setOrderStatusStats(statusStats);

        dto.setRecentOrders(orderRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(o -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", o.getId());
                    m.put("orderNumber", o.getOrderNumber());
                    m.put("buyerName", o.getBuyer().getFullName());
                    m.put("totalAmount", o.getTotalAmount());
                    m.put("status", o.getOverallStatus().name());
                    m.put("paymentStatus", o.getPaymentStatus().name());
                    m.put("createdAt", o.getCreatedAt().toString());
                    return m;
                }).toList());

        dto.setRecentPayments(paymentRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", p.getId());
                    m.put("orderNumber", p.getOrder().getOrderNumber());
                    m.put("transactionReference", p.getTransactionReference());
                    m.put("amount", p.getAmount());
                    m.put("method", p.getPaymentMethod().name());
                    m.put("status", p.getStatus().name());
                    m.put("simulated", p.isSimulated());
                    m.put("createdAt", p.getCreatedAt().toString());
                    return m;
                }).toList());

        return dto;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserSummaryDto> listUsers(Role role, Boolean active, String search, int page, int size) {
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();
        Page<User> users = userRepository.searchUsers(
                role, active, cleanSearch,
                PageRequest.of(Math.max(page, 0), Math.min(size, 50), Sort.by("createdAt").descending()));
        return PageResponse.from(users, authService::buildUserSummary);
    }

    @Transactional
    public UserSummaryDto toggleUserStatus(Long adminId, Long targetUserId, boolean active) {
        if (adminId.equals(targetUserId) && !active) {
            throw new BadRequestException("You cannot deactivate your own admin account.");
        }
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setActive(active);
        userRepository.save(user);
        return authService.buildUserSummary(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<FarmerProfileDto> listFarmersByVerification(VerificationStatus status, int page, int size) {
        return farmerService.listFarmers(status, null, null,
                PageRequest.of(Math.max(page, 0), Math.min(size, 50), Sort.by("createdAt").descending()));
    }

    @Transactional
    public FarmerProfileDto updateFarmerVerification(Long adminId, Long farmerId, VerificationStatus status, String notes) {
        FarmerProfile fp = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found."));
        User admin = userRepository.findById(adminId).orElse(null);
        fp.setVerificationStatus(status);
        fp.setVerificationNotes(notes);
        fp.setVerifiedBy(admin);
        fp.setVerifiedAt(Instant.now());
        farmerRepository.save(fp);

        notificationService.create(
                fp.getUser(),
                NotificationType.FARMER_VERIFICATION,
                "Farm Verification " + status.name(),
                "Your farm '" + fp.getFarmName() + "' verification status is now " + status.name()
                        + (notes != null && !notes.isBlank() ? ". Note: " + notes : "."),
                "FARMER",
                fp.getId()
        );

        return farmerService.toDto(fp);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductDto> listAllProducts(ModerationStatus status, int page, int size) {
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(size, 50), Sort.by("createdAt").descending());
        Page<Product> result = productRepository.findAll(
                ProductSpecifications.filter(null, null, null, null, null, null, null, null, null, null, null, status),
                pr);
        return PageResponse.from(result, ProductMapper::toDto);
    }

    @Transactional
    public ProductDto moderateProduct(Long productId, ModerationStatus status, String notes) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        product.setModerationStatus(status);
        product.setModerationNotes(notes);
        if (status != ModerationStatus.ACTIVE) {
            product.setAvailable(false);
        } else if (product.getQuantityAvailable().compareTo(BigDecimal.ZERO) > 0) {
            product.setAvailable(true);
        }
        productRepository.save(product);
        return ProductMapper.toDto(product);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderDto> listAllOrders(OrderStatus status, String search, int page, int size) {
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();
        Page<Order> result = orderRepository.searchOrders(
                status, cleanSearch, PageRequest.of(Math.max(page, 0), Math.min(size, 50)));
        return PageResponse.from(result, OrderMapper::toDto);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewDto> listAllReviews(int page, int size) {
        return PageResponse.from(
                reviewRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), Math.min(size, 50))),
                reviewService::toDto);
    }

    @Transactional
    public ReviewDto moderateReview(Long reviewId, ReviewStatus status, String notes) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        review.setStatus(status);
        review.setModerationNotes(notes);
        reviewRepository.save(review);
        reviewService.recomputeRatings(review.getProduct().getId(), review.getFarmer().getId());
        return reviewService.toDto(review);
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> listContactMessages(int page, int size) {
        Page<ContactMessage> result = contactMessageRepository.findAllByOrderByCreatedAtDesc(
                PageRequest.of(Math.max(page, 0), Math.min(size, 50)));
        return PageResponse.from(result, m -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("name", m.getName());
            map.put("email", m.getEmail());
            map.put("phone", m.getPhone());
            map.put("subject", m.getSubject());
            map.put("message", m.getMessage());
            map.put("status", m.getStatus().name());
            map.put("createdAt", m.getCreatedAt().toString());
            return map;
        });
    }
}
