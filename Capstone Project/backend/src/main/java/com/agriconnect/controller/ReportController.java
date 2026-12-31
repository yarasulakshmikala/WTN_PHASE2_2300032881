package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.common.PageResponse;
import com.agriconnect.entity.Product;
import com.agriconnect.entity.ProductReport;
import com.agriconnect.entity.User;
import com.agriconnect.entity.enums.ReportStatus;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.ProductReportRepository;
import com.agriconnect.repository.ProductRepository;
import com.agriconnect.repository.UserRepository;
import com.agriconnect.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Product Reports", description = "Flagging listings and admin resolution")
public class ReportController {

    private final ProductReportRepository reportRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReportController(ProductReportRepository reportRepository,
                            ProductRepository productRepository,
                            UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/products/{productId}")
    @Operation(summary = "Report a suspicious or inappropriate product listing")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(@PathVariable Long productId,
                                                                   @Valid @RequestBody CreateReportRequest req) {
        Long userId = SecurityUtils.getCurrentUserId();
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        ProductReport report = new ProductReport();
        report.setProduct(product);
        report.setReporter(reporter);
        report.setReason(req.reason().trim());
        report.setDescription(req.description());
        report.setStatus(ReportStatus.OPEN);
        report = reportRepository.save(report);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Report submitted for admin review.", toMap(report)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List reported products (Admin)")
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(size, 50));
        Page<ProductReport> result = (status == null)
                ? reportRepository.findAllByOrderByCreatedAtDesc(pr)
                : reportRepository.findByStatusOrderByCreatedAtDesc(status, pr);
        return ApiResponse.ok(PageResponse.from(result, this::toMap));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update report status & notes (Admin)")
    @Transactional
    public ApiResponse<Map<String, Object>> resolve(@PathVariable Long id,
                                                    @Valid @RequestBody ResolveReportRequest req) {
        ProductReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        User admin = userRepository.findById(SecurityUtils.getCurrentUserId()).orElse(null);
        report.setStatus(req.status());
        report.setAdminNotes(req.adminNotes());
        report.setResolvedBy(admin);
        report.setResolvedAt(Instant.now());
        reportRepository.save(report);
        return ApiResponse.ok("Report updated.", toMap(report));
    }

    private Map<String, Object> toMap(ProductReport r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("productId", r.getProduct().getId());
        m.put("productName", r.getProduct().getName());
        m.put("reporterName", r.getReporter().getFullName());
        m.put("reason", r.getReason());
        m.put("description", r.getDescription());
        m.put("status", r.getStatus().name());
        m.put("adminNotes", r.getAdminNotes());
        m.put("createdAt", r.getCreatedAt().toString());
        return m;
    }

    public record CreateReportRequest(
            @NotBlank @Size(max = 120) String reason,
            @Size(max = 1000) String description
    ) {}

    public record ResolveReportRequest(
            @NotNull ReportStatus status,
            @Size(max = 500) String adminNotes
    ) {}
}
