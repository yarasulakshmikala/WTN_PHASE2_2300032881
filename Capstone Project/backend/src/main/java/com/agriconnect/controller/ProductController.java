package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.dto.product.ProductImageDto;
import com.agriconnect.dto.product.ProductRequest;
import com.agriconnect.entity.enums.FarmingMethod;
import com.agriconnect.entity.enums.QualityGrade;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Marketplace discovery, filtering, sorting, and farmer product CRUD")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate active marketplace products")
    public ApiResponse<PageResponse<ProductDto>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) QualityGrade qualityGrade,
            @RequestParam(required = false) FarmingMethod farmingMethod,
            @RequestParam(defaultValue = "newest") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(productService.searchPublicProducts(
                search, categoryId, category, minPrice, maxPrice,
                state, district, farmerId, available, qualityGrade, farmingMethod,
                sortBy, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full product details")
    public ApiResponse<ProductDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(productService.getById(id));
    }

    @GetMapping("/{id}/related")
    @Operation(summary = "Get related products in the same category")
    public ApiResponse<List<ProductDto>> getRelated(@PathVariable Long id,
                                                    @RequestParam(defaultValue = "4") int limit) {
        return ApiResponse.ok(productService.getRelatedProducts(id, limit));
    }

    @GetMapping("/farmer/me")
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "List products owned by the logged-in farmer")
    public ApiResponse<PageResponse<ProductDto>> getMyProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(productService.getFarmerProducts(SecurityUtils.getCurrentUserId(), page, size));
    }

    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    @Operation(summary = "Create a new agricultural product listing (Farmer)")
    public ResponseEntity<ApiResponse<ProductDto>> create(@Valid @RequestBody ProductRequest request) {
        ProductDto created = productService.create(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Product listed successfully.", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Update a product listing (owning Farmer or Admin)")
    public ApiResponse<ProductDto> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok("Product updated successfully.",
                productService.update(SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Delete a product listing (owning Farmer or Admin)")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.delete(SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id);
        return ApiResponse.okMessage("Product deleted successfully.");
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Upload an image for a product")
    public ResponseEntity<ApiResponse<ProductImageDto>> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean primary) {
        ProductImageDto img = productService.uploadImage(
                SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id, file, primary);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Product image uploaded.", img));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    @Operation(summary = "Delete a product image")
    public ApiResponse<Void> deleteImage(@PathVariable Long id, @PathVariable Long imageId) {
        productService.deleteImage(SecurityUtils.getCurrentUserId(), SecurityUtils.isAdmin(), id, imageId);
        return ApiResponse.okMessage("Product image removed.");
    }
}
