package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.review.ReviewDto;
import com.agriconnect.dto.review.ReviewRequest;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.ReviewStatus;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ConflictException;
import com.agriconnect.exception.ForbiddenException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final FarmerProfileRepository farmerRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         OrderItemRepository orderItemRepository,
                         ProductRepository productRepository,
                         FarmerProfileRepository farmerRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.farmerRepository = farmerRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ReviewDto createReview(Long buyerId, ReviewRequest request) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        // Enforce verified purchase restriction (must have a DELIVERED order item for this product)
        List<OrderItem> delivered = orderItemRepository.findDeliveredItemsByBuyerAndProduct(buyerId, product.getId());
        if (delivered.isEmpty()) {
            throw new BadRequestException("You can only review products from orders that have been delivered to you.");
        }

        OrderItem eligible = delivered.stream()
                .filter(oi -> !reviewRepository.existsByBuyerIdAndOrderItemId(buyerId, oi.getId()))
                .findFirst()
                .orElseThrow(() -> new ConflictException("You have already reviewed all delivered purchases of this product."));

        Review review = new Review();
        review.setProduct(product);
        review.setFarmer(product.getFarmer());
        review.setBuyer(buyer);
        review.setOrderItem(eligible);
        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setComment(request.getComment().trim());
        review.setVerifiedPurchase(true);
        review.setStatus(ReviewStatus.VISIBLE);
        review = reviewRepository.save(review);

        recomputeRatings(product.getId(), product.getFarmer().getId());
        return toDto(review);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewDto> getProductReviews(Long productId, int page, int size) {
        Page<Review> result = reviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(
                productId, ReviewStatus.VISIBLE, PageRequest.of(Math.max(page, 0), Math.min(size, 50)));
        return PageResponse.from(result, this::toDto);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewDto> getFarmerReviews(Long farmerId, int page, int size) {
        Page<Review> result = reviewRepository.findByFarmerIdAndStatusOrderByCreatedAtDesc(
                farmerId, ReviewStatus.VISIBLE, PageRequest.of(Math.max(page, 0), Math.min(size, 50)));
        return PageResponse.from(result, this::toDto);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewDto> getMyReviews(Long buyerId, int page, int size) {
        return PageResponse.from(
                reviewRepository.findByBuyerIdOrderByCreatedAtDesc(
                        buyerId, PageRequest.of(Math.max(page, 0), Math.min(size, 50))),
                this::toDto);
    }

    @Transactional
    public void deleteReview(Long userId, boolean isAdmin, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        if (!isAdmin && !review.getBuyer().getId().equals(userId)) {
            throw new ForbiddenException("You can only delete your own reviews.");
        }
        Long productId = review.getProduct().getId();
        Long farmerId = review.getFarmer().getId();
        reviewRepository.delete(review);
        recomputeRatings(productId, farmerId);
    }

    public void recomputeRatings(Long productId, Long farmerId) {
        Object[] pStats = reviewRepository.calculateProductRatingStats(productId);
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null && pStats != null) {
            Object[] row = (pStats.length > 0 && pStats[0] instanceof Object[] nested) ? nested : pStats;
            double avg = row[0] == null ? 0.0 : ((Number) row[0]).doubleValue();
            int count = row[1] == null ? 0 : ((Number) row[1]).intValue();
            product.setAvgRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
            product.setTotalReviews(count);
            productRepository.save(product);
        }

        Object[] fStats = reviewRepository.calculateFarmerRatingStats(farmerId);
        FarmerProfile farmer = farmerRepository.findById(farmerId).orElse(null);
        if (farmer != null && fStats != null) {
            Object[] row = (fStats.length > 0 && fStats[0] instanceof Object[] nested) ? nested : fStats;
            double avg = row[0] == null ? 0.0 : ((Number) row[0]).doubleValue();
            int count = row[1] == null ? 0 : ((Number) row[1]).intValue();
            farmer.setAvgRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
            farmer.setTotalReviews(count);
            farmerRepository.save(farmer);
        }
    }

    public ReviewDto toDto(Review r) {
        ReviewDto dto = new ReviewDto();
        dto.setId(r.getId());
        dto.setProductId(r.getProduct().getId());
        dto.setProductName(r.getProduct().getName());
        dto.setFarmerId(r.getFarmer().getId());
        dto.setFarmName(r.getFarmer().getFarmName());
        dto.setBuyerId(r.getBuyer().getId());
        dto.setBuyerName(r.getBuyer().getFullName());
        dto.setRating(r.getRating());
        dto.setTitle(r.getTitle());
        dto.setComment(r.getComment());
        dto.setVerifiedPurchase(r.isVerifiedPurchase());
        dto.setStatus(r.getStatus());
        dto.setModerationNotes(r.getModerationNotes());
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }
}
