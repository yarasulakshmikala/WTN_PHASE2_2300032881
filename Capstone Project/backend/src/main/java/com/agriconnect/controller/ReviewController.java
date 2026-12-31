package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.review.ReviewDto;
import com.agriconnect.dto.review.ReviewRequest;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@Tag(name = "Reviews & Ratings", description = "Verified-purchase product reviews and farmer ratings")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "List visible reviews for a product")
    public ApiResponse<PageResponse<ReviewDto>> getProductReviews(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(reviewService.getProductReviews(productId, page, size));
    }

    @GetMapping("/farmer/{farmerId}")
    @Operation(summary = "List visible reviews for a farmer")
    public ApiResponse<PageResponse<ReviewDto>> getFarmerReviews(
            @PathVariable Long farmerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(reviewService.getFarmerReviews(farmerId, page, size));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "List reviews submitted by the logged-in buyer")
    public ApiResponse<PageResponse<ReviewDto>> getMyReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(reviewService.getMyReviews(SecurityUtils.getCurrentUserId(), page, size));
    }

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Submit a verified-purchase product review")
    public ResponseEntity<ApiResponse<ReviewDto>> create(@Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Review submitted.",
                        reviewService.createReview(SecurityUtils.getCurrentUserId(), request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a review (author or Admin)")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        reviewService.deleteReview(SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id);
        return ApiResponse.okMessage("Review deleted.");
    }
}
