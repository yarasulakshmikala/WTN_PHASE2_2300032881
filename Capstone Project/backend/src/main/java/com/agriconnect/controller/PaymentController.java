package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.payment.PaymentDto;
import com.agriconnect.dto.payment.VerifyPaymentRequest;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments", description = "COD & clearly labeled SIMULATED online payment workflow")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}/initiate")
    @PreAuthorize("hasAnyRole('BUYER', 'ADMIN')")
    @Operation(summary = "Initiate a simulated online payment attempt for an order")
    public ResponseEntity<ApiResponse<PaymentDto>> initiate(@PathVariable Long orderId) {
        PaymentDto payment = paymentService.initiatePayment(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), orderId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Simulated payment initiated.", payment));
    }

    @PostMapping("/{paymentId}/verify")
    @PreAuthorize("hasAnyRole('BUYER', 'ADMIN')")
    @Operation(summary = "Complete/verify a simulated online payment (success or failure)")
    public ApiResponse<PaymentDto> verify(@PathVariable Long paymentId,
                                          @Valid @RequestBody VerifyPaymentRequest request) {
        PaymentDto payment = paymentService.verifySimulatedPayment(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), paymentId, request);
        return ApiResponse.ok("Simulated payment processed.", payment);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get payment history for an order")
    public ApiResponse<List<PaymentDto>> getOrderPayments(@PathVariable Long orderId) {
        return ApiResponse.ok(paymentService.getOrderPayments(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), orderId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Get logged-in buyer's payment history")
    public ApiResponse<PageResponse<PaymentDto>> getMyPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ApiResponse.ok(paymentService.getMyPayments(SecurityUtils.getCurrentUserId(), page, size));
    }
}
