package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.dto.auth.UserSummaryDto;
import com.agriconnect.dto.user.AddressDto;
import com.agriconnect.dto.user.AddressRequest;
import com.agriconnect.dto.user.UpdateProfileRequest;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users & Addresses", description = "Profile management, avatar upload, and saved delivery addresses")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    @Operation(summary = "Get current user's profile")
    public ApiResponse<UserSummaryDto> getProfile() {
        return ApiResponse.ok(userService.getProfile(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update current user's profile")
    public ApiResponse<UserSummaryDto> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Profile updated successfully.",
                userService.updateProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @PostMapping(value = "/profile/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload or replace profile avatar image")
    public ApiResponse<UserSummaryDto> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Avatar uploaded successfully.",
                userService.updateAvatar(SecurityUtils.getCurrentUserId(), file));
    }

    @GetMapping("/addresses")
    @Operation(summary = "List saved delivery addresses")
    public ApiResponse<List<AddressDto>> getAddresses() {
        return ApiResponse.ok(userService.getAddresses(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/addresses")
    @Operation(summary = "Add a new delivery address")
    public ResponseEntity<ApiResponse<AddressDto>> createAddress(@Valid @RequestBody AddressRequest request) {
        AddressDto created = userService.createAddress(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Address added successfully.", created));
    }

    @PutMapping("/addresses/{addressId}")
    @Operation(summary = "Update an existing delivery address")
    public ApiResponse<AddressDto> updateAddress(@PathVariable Long addressId,
                                                 @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok("Address updated successfully.",
                userService.updateAddress(SecurityUtils.getCurrentUserId(), addressId, request));
    }

    @PutMapping("/addresses/{addressId}/default")
    @Operation(summary = "Mark an address as default")
    public ApiResponse<AddressDto> setDefault(@PathVariable Long addressId) {
        return ApiResponse.ok("Default address updated.",
                userService.setDefaultAddress(SecurityUtils.getCurrentUserId(), addressId));
    }

    @DeleteMapping("/addresses/{addressId}")
    @Operation(summary = "Delete a saved delivery address")
    public ApiResponse<Void> deleteAddress(@PathVariable Long addressId) {
        userService.deleteAddress(SecurityUtils.getCurrentUserId(), addressId);
        return ApiResponse.okMessage("Address deleted successfully.");
    }
}
