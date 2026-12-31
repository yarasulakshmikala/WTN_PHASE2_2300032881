package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.admin.AdminDashboardDto;
import com.agriconnect.dto.auth.UserSummaryDto;
import com.agriconnect.dto.farmer.FarmerProfileDto;
import com.agriconnect.dto.order.OrderDto;
import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.dto.review.ReviewDto;
import com.agriconnect.entity.enums.*;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Management", description = "Platform analytics, verification, moderation, and monitoring")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform KPIs, charts data, and recent transactions")
    public ApiResponse<AdminDashboardDto> dashboard() {
        return ApiResponse.ok(adminService.getDashboard());
    }

    @GetMapping("/users")
    @Operation(summary = "List and filter all users")
    public ApiResponse<PageResponse<UserSummaryDto>> users(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminService.listUsers(role, active, search, page, size));
    }

    @PatchMapping("/users/{userId}/status")
    @Operation(summary = "Activate or deactivate a user account")
    public ApiResponse<UserSummaryDto> toggleUser(@PathVariable Long userId,
                                                  @Valid @RequestBody UserStatusRequest req) {
        return ApiResponse.ok("User status updated.",
                adminService.toggleUserStatus(SecurityUtils.getCurrentUserId(), userId, req.active()));
    }

    @GetMapping("/farmers")
    @Operation(summary = "List farmers for verification management")
    public ApiResponse<PageResponse<FarmerProfileDto>> farmers(
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminService.listFarmersByVerification(status, page, size));
    }

    @PatchMapping("/farmers/{farmerId}/verification")
    @Operation(summary = "Approve or reject a farmer verification")
    public ApiResponse<FarmerProfileDto> verifyFarmer(@PathVariable Long farmerId,
                                                      @Valid @RequestBody VerificationRequest req) {
        return ApiResponse.ok("Farmer verification updated.",
                adminService.updateFarmerVerification(
                        SecurityUtils.getCurrentUserId(), farmerId, req.status(), req.notes()));
    }

    @GetMapping("/products")
    @Operation(summary = "List all products for moderation")
    public ApiResponse<PageResponse<ProductDto>> products(
            @RequestParam(required = false) ModerationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminService.listAllProducts(status, page, size));
    }

    @PatchMapping("/products/{productId}/moderation")
    @Operation(summary = "Moderate a product listing")
    public ApiResponse<ProductDto> moderateProduct(@PathVariable Long productId,
                                                   @Valid @RequestBody ModerationRequest req) {
        return ApiResponse.ok("Product moderation status updated.",
                adminService.moderateProduct(productId, req.status(), req.notes()));
    }

    @GetMapping("/orders")
    @Operation(summary = "List all platform orders")
    public ApiResponse<PageResponse<OrderDto>> orders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminService.listAllOrders(status, search, page, size));
    }

    @GetMapping("/reviews")
    @Operation(summary = "List all reviews for moderation")
    public ApiResponse<PageResponse<ReviewDto>> reviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminService.listAllReviews(page, size));
    }

    @PatchMapping("/reviews/{reviewId}/moderation")
    @Operation(summary = "Moderate a review (VISIBLE / HIDDEN / REMOVED)")
    public ApiResponse<ReviewDto> moderateReview(@PathVariable Long reviewId,
                                                 @Valid @RequestBody ReviewModerationRequest req) {
        return ApiResponse.ok("Review moderation updated.",
                adminService.moderateReview(reviewId, req.status(), req.notes()));
    }

    @GetMapping("/contact-messages")
    @Operation(summary = "List public contact inquiries")
    public ApiResponse<PageResponse<Map<String, Object>>> contactMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminService.listContactMessages(page, size));
    }

    public record UserStatusRequest(@NotNull Boolean active) {}
    public record VerificationRequest(@NotNull VerificationStatus status, String notes) {}
    public record ModerationRequest(@NotNull ModerationStatus status, String notes) {}
    public record ReviewModerationRequest(@NotNull ReviewStatus status, String notes) {}
}
