package com.agriconnect.repository;

import com.agriconnect.entity.Review;
import com.agriconnect.entity.enums.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, ReviewStatus status, Pageable pageable);
    Page<Review> findByFarmerIdAndStatusOrderByCreatedAtDesc(Long farmerId, ReviewStatus status, Pageable pageable);
    Page<Review> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);
    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);
    boolean existsByBuyerIdAndOrderItemId(Long buyerId, Long orderItemId);

    @Query("SELECT AVG(r.rating), COUNT(r) FROM Review r WHERE r.product.id = :productId AND r.status = 'VISIBLE'")
    Object[] calculateProductRatingStats(@Param("productId") Long productId);

    @Query("SELECT AVG(r.rating), COUNT(r) FROM Review r WHERE r.farmer.id = :farmerId AND r.status = 'VISIBLE'")
    Object[] calculateFarmerRatingStats(@Param("farmerId") Long farmerId);

    Optional<Review> findByIdAndBuyerId(Long id, Long buyerId);
}
