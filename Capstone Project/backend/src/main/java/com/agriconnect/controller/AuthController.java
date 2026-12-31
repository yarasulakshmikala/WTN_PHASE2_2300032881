package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.dto.auth.*;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Registration, login, logout, password reset, and current user")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new FARMER or BUYER account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Account registered successfully.", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and receive a JWT access token")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Login successful.", authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout current user (client discards JWT token)")
    public ApiResponse<Void> logout() {
        return ApiResponse.okMessage("Logged out successfully. Please clear your token on the client.");
    }

    @GetMapping("/me")
    @Operation(summary = "Get currently authenticated user details")
    public ApiResponse<UserSummaryDto> me() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ApiResponse.ok(authService.getCurrentUserSummary(userId));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request a password reset token (demo mode logs & returns token)")
    public ApiResponse<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ApiResponse.ok(authService.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using a valid reset token")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.okMessage("Password has been reset successfully. You may now log in.");
    }
}
