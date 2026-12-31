package com.agriconnect.repository;

import com.agriconnect.entity.SellerOrder;
import com.agriconnect.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface SellerOrderRepository extends JpaRepository<SellerOrder, Long> {
    Page<SellerOrder> findByFarmerIdOrderByCreatedAtDesc(Long farmerId, Pageable pageable);
    Page<SellerOrder> findByFarmerIdAndStatusOrderByCreatedAtDesc(Long farmerId, OrderStatus status, Pageable pageable);
    Optional<SellerOrder> findByIdAndFarmerId(Long id, Long farmerId);
    List<SellerOrder> findByOrderId(Long orderId);
    long countByFarmerId(Long farmerId);
    long countByFarmerIdAndStatus(Long farmerId, OrderStatus status);

    @Query("SELECT COALESCE(SUM(so.totalAmount), 0) FROM SellerOrder so WHERE so.farmer.id = :farmerId AND so.status = 'DELIVERED'")
    BigDecimal sumDeliveredRevenueByFarmer(@Param("farmerId") Long farmerId);

    @Query("SELECT COALESCE(SUM(so.totalAmount), 0) FROM SellerOrder so WHERE so.farmer.id = :farmerId AND so.status <> 'CANCELLED'")
    BigDecimal sumActiveSalesByFarmer(@Param("farmerId") Long farmerId);

    List<SellerOrder> findTop10ByFarmerIdOrderByCreatedAtDesc(Long farmerId);
}
