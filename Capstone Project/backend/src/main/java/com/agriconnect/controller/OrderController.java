package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.order.CancelOrderRequest;
import com.agriconnect.dto.order.CheckoutRequest;
import com.agriconnect.dto.order.OrderDto;
import com.agriconnect.dto.order.UpdateOrderStatusRequest;
import com.agriconnect.entity.enums.OrderStatus;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Checkout, multi-farmer seller orders, status management, and cancellation")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Place order from buyer cart (server-side totals & stock locking)")
    public ResponseEntity<ApiResponse<OrderDto>> checkout(@Valid @RequestBody CheckoutRequest request) {
        OrderDto order = orderService.checkout(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Order placed successfully.", order));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "List logged-in buyer's orders")
    public ApiResponse<PageResponse<OrderDto>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(orderService.getMyOrders(SecurityUtils.getCurrentUserId(), page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details (owning buyer, involved farmer, or admin)")
    public ApiResponse<OrderDto> getOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrderById(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('BUYER', 'ADMIN')")
    @Operation(summary = "Cancel an order and restore stock when eligible")
    public ApiResponse<OrderDto> cancelOrder(@PathVariable Long id,
                                             @RequestBody(required = false) CancelOrderRequest request) {
        return ApiResponse.ok("Order cancelled.",
                orderService.cancelOrder(SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id, request));
    }

    @GetMapping("/seller/me")
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "List farmer's incoming seller suborders")
    public ApiResponse<PageResponse<OrderDto.SellerOrderDto>> getFarmerOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ApiResponse.ok(orderService.getFarmerSellerOrders(
                SecurityUtils.getCurrentUserId(), status, page, size));
    }

    @GetMapping("/seller/{sellerOrderId}")
    @Operation(summary = "Get seller suborder details")
    public ApiResponse<OrderDto.SellerOrderDto> getSellerOrder(@PathVariable Long sellerOrderId) {
        return ApiResponse.ok(orderService.getSellerOrderById(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), sellerOrderId));
    }

    @PatchMapping("/seller/{sellerOrderId}/status")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Update seller suborder fulfillment status")
    public ApiResponse<OrderDto.SellerOrderDto> updateSellerOrderStatus(
            @PathVariable Long sellerOrderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ApiResponse.ok("Suborder status updated.",
                orderService.updateSellerOrderStatus(
                        SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), sellerOrderId, request));
    }
}
