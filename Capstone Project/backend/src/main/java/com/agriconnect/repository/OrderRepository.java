package com.agriconnect.repository;

import com.agriconnect.entity.Order;
import com.agriconnect.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    Page<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);
    Optional<Order> findByIdAndBuyerId(Long id, Long buyerId);
    long countByOverallStatus(OrderStatus status);
    long countByBuyerId(Long buyerId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.overallStatus = 'DELIVERED' OR o.paymentStatus = 'PAID'")
    BigDecimal sumCompletedRevenue();

    @Query("SELECT o FROM Order o WHERE (:status IS NULL OR o.overallStatus = :status) " +
            "AND (:search IS NULL OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
            " OR LOWER(o.buyer.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            " OR LOWER(o.buyer.email) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "ORDER BY o.createdAt DESC")
    Page<Order> searchOrders(@Param("status") OrderStatus status,
                             @Param("search") String search,
                             Pageable pageable);

    @Query("SELECT o.overallStatus, COUNT(o) FROM Order o GROUP BY o.overallStatus")
    List<Object[]> countOrdersByStatus();

    List<Order> findTop10ByOrderByCreatedAtDesc();
}
