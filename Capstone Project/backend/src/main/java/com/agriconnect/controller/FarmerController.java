package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.farmer.FarmerDashboardDto;
import com.agriconnect.dto.farmer.FarmerProfileDto;
import com.agriconnect.dto.farmer.FarmerProfileUpdateRequest;
import com.agriconnect.entity.enums.VerificationStatus;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.FarmerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/farmers")
@Tag(name = "Farmers", description = "Public farmer directory, farm profile, and farmer dashboard")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @GetMapping
    @Operation(summary = "List farmers publicly with optional filters")
    public ApiResponse<PageResponse<FarmerProfileDto>> listFarmers(
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(farmerService.listFarmers(
                status, state, search, PageRequest.of(page, Math.min(size, 50), Sort.by("createdAt").descending())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get public farmer profile by farmerProfileId")
    public ApiResponse<FarmerProfileDto> getFarmer(@PathVariable Long id) {
        return ApiResponse.ok(farmerService.getPublicProfile(id));
    }

    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "Get logged-in farmer's profile")
    public ApiResponse<FarmerProfileDto> getMyProfile() {
        return ApiResponse.ok(farmerService.getMyProfile(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/me/profile")
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "Update logged-in farmer's profile")
    public ApiResponse<FarmerProfileDto> updateMyProfile(@Valid @RequestBody FarmerProfileUpdateRequest request) {
        return ApiResponse.ok("Farm profile updated.",
                farmerService.updateMyProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @PostMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "Upload farm profile photo")
    public ApiResponse<FarmerProfileDto> uploadPhoto(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Farm photo updated.",
                farmerService.uploadPhoto(SecurityUtils.getCurrentUserId(), file));
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "Get logged-in farmer's dashboard summary & recent orders")
    public ApiResponse<FarmerDashboardDto> getDashboard() {
        return ApiResponse.ok(farmerService.getDashboard(SecurityUtils.getCurrentUserId()));
    }
}
