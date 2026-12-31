package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.dto.cart.CartDto;
import com.agriconnect.dto.cart.CartItemRequest;
import com.agriconnect.dto.cart.UpdateCartItemRequest;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@PreAuthorize("hasRole('BUYER')")
@Tag(name = "Shopping Cart", description = "Buyer persistent shopping cart with server-side totals")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get buyer cart")
    public ApiResponse<CartDto> getCart() {
        return ApiResponse.ok(cartService.getCart(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/items")
    @Operation(summary = "Add product to cart")
    public ApiResponse<CartDto> addItem(@Valid @RequestBody CartItemRequest request) {
        return ApiResponse.ok("Item added to cart.", cartService.addItem(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ApiResponse<CartDto> updateItem(@PathVariable Long itemId,
                                           @Valid @RequestBody UpdateCartItemRequest request) {
        return ApiResponse.ok("Cart updated.", cartService.updateItem(SecurityUtils.getCurrentUserId(), itemId, request));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove item from cart")
    public ApiResponse<CartDto> removeItem(@PathVariable Long itemId) {
        return ApiResponse.ok("Item removed from cart.", cartService.removeItem(SecurityUtils.getCurrentUserId(), itemId));
    }

    @DeleteMapping("/clear")
    @Operation(summary = "Clear all items from cart")
    public ApiResponse<CartDto> clear() {
        return ApiResponse.ok("Cart cleared.", cartService.clearCart(SecurityUtils.getCurrentUserId()));
    }
}
