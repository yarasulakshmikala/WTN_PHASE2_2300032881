package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
@PreAuthorize("hasRole('BUYER')")
@Tag(name = "Wishlist", description = "Buyer saved products wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    @Operation(summary = "Get buyer wishlist")
    public ApiResponse<List<ProductDto>> getWishlist() {
        return ApiResponse.ok(wishlistService.getWishlist(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/items/{productId}")
    @Operation(summary = "Add product to wishlist")
    public ApiResponse<List<ProductDto>> add(@PathVariable Long productId) {
        return ApiResponse.ok("Added to wishlist.",
                wishlistService.addProduct(SecurityUtils.getCurrentUserId(), productId));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove product from wishlist")
    public ApiResponse<List<ProductDto>> remove(@PathVariable Long productId) {
        return ApiResponse.ok("Removed from wishlist.",
                wishlistService.removeProduct(SecurityUtils.getCurrentUserId(), productId));
    }
}
