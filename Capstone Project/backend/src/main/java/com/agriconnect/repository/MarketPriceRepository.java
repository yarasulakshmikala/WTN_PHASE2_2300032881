package com.agriconnect.repository;

import com.agriconnect.entity.MarketPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MarketPriceRepository extends JpaRepository<MarketPrice, Long> {

    @Query("SELECT m FROM MarketPrice m WHERE " +
            "(:crop IS NULL OR LOWER(m.cropName) LIKE LOWER(CONCAT('%', :crop, '%'))) AND " +
            "(:state IS NULL OR LOWER(m.state) = LOWER(:state)) AND " +
            "(:district IS NULL OR LOWER(m.district) = LOWER(:district)) AND " +
            "(:categoryId IS NULL OR m.category.id = :categoryId) " +
            "ORDER BY m.priceDate DESC, m.cropName ASC")
    Page<MarketPrice> searchPrices(@Param("crop") String crop,
                                   @Param("state") String state,
                                   @Param("district") String district,
                                   @Param("categoryId") Long categoryId,
                                   Pageable pageable);

    List<MarketPrice> findByCropNameIgnoreCaseOrderByPriceDateAsc(String cropName);

    @Query("SELECT DISTINCT m.cropName FROM MarketPrice m ORDER BY m.cropName ASC")
    List<String> findDistinctCropNames();

    @Query("SELECT DISTINCT m.state FROM MarketPrice m ORDER BY m.state ASC")
    List<String> findDistinctStates();
}
