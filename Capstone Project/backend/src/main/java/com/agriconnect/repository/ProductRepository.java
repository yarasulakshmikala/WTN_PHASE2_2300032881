package com.agriconnect.repository;

import com.agriconnect.entity.Product;
import com.agriconnect.entity.enums.ModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);
    boolean existsBySlug(String slug);
    Page<Product> findByFarmerId(Long farmerId, Pageable pageable);
    long countByFarmerId(Long farmerId);
    long countByFarmerIdAndAvailableTrue(Long farmerId);
    long countByModerationStatus(ModerationStatus status);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.id <> :excludeId " +
            "AND p.available = true AND p.moderationStatus = 'ACTIVE' ORDER BY p.avgRating DESC, p.createdAt DESC")
    List<Product> findRelatedProducts(@Param("categoryId") Long categoryId,
                                      @Param("excludeId") Long excludeId,
                                      Pageable pageable);

    @Query("SELECT p.category.name, COUNT(p) FROM Product p GROUP BY p.category.name ORDER BY COUNT(p) DESC")
    List<Object[]> countProductsByCategory();
}
