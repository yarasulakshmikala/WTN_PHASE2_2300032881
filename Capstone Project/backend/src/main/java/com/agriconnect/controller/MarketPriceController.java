package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.market.MarketPriceDto;
import com.agriconnect.dto.market.MarketPriceRequest;
import com.agriconnect.security.SecurityUtils;
import com.agriconnect.service.MarketPriceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/market-prices")
@Tag(name = "Market Prices", description = "Sample & admin-managed mandi price comparisons and trends")
public class MarketPriceController {

    private final MarketPriceService marketPriceService;

    public MarketPriceController(MarketPriceService marketPriceService) {
        this.marketPriceService = marketPriceService;
    }

    @GetMapping
    @Operation(summary = "Search crop market prices (clearly marked if sample data)")
    public ApiResponse<PageResponse<MarketPriceDto>> search(
            @RequestParam(required = false) String crop,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(marketPriceService.search(crop, state, district, categoryId, page, size));
    }

    @GetMapping("/trends")
    @Operation(summary = "Get date-ordered price trend records for a crop")
    public ApiResponse<List<MarketPriceDto>> trends(@RequestParam String crop) {
        return ApiResponse.ok(marketPriceService.getTrends(crop));
    }

    @GetMapping("/metadata")
    @Operation(summary = "List distinct crops and states in market price records")
    public ApiResponse<Map<String, List<String>>> metadata() {
        return ApiResponse.ok(marketPriceService.getMetadata());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a market price record (Admin)")
    public ResponseEntity<ApiResponse<MarketPriceDto>> create(@Valid @RequestBody MarketPriceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Market price record added.",
                        marketPriceService.create(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a market price record (Admin)")
    public ApiResponse<MarketPriceDto> update(@PathVariable Long id, @Valid @RequestBody MarketPriceRequest request) {
        return ApiResponse.ok("Market price record updated.", marketPriceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a market price record (Admin)")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        marketPriceService.delete(id);
        return ApiResponse.okMessage("Market price record deleted.");
    }
}
