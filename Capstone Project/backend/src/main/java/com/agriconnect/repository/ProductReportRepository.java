package com.agriconnect.repository;

import com.agriconnect.entity.ProductReport;
import com.agriconnect.entity.enums.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductReportRepository extends JpaRepository<ProductReport, Long> {
    Page<ProductReport> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<ProductReport> findByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);
    long countByStatus(ReportStatus status);
}
