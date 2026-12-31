package com.agriconnect.repository;

import com.agriconnect.entity.Product;
import com.agriconnect.entity.enums.FarmingMethod;
import com.agriconnect.entity.enums.ModerationStatus;
import com.agriconnect.entity.enums.QualityGrade;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ProductSpecifications {
    private ProductSpecifications() {}

    public static Specification<Product> filter(
            String search,
            Long categoryId,
            String categorySlug,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String state,
            String district,
            Long farmerId,
            Boolean available,
            QualityGrade qualityGrade,
            FarmingMethod farmingMethod,
            ModerationStatus moderationStatus) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (moderationStatus != null) {
                predicates.add(cb.equal(root.get("moderationStatus"), moderationStatus));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("cropVariety")), pattern),
                        cb.like(cb.lower(root.get("district")), pattern),
                        cb.like(cb.lower(root.get("state")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (categorySlug != null && !categorySlug.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category").get("slug")), categorySlug.trim().toLowerCase()));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("pricePerUnit"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("pricePerUnit"), maxPrice));
            }
            if (state != null && !state.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("state")), state.trim().toLowerCase()));
            }
            if (district != null && !district.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("district")), district.trim().toLowerCase()));
            }
            if (farmerId != null) {
                predicates.add(cb.equal(root.get("farmer").get("id"), farmerId));
            }
            if (available != null) {
                predicates.add(cb.equal(root.get("available"), available));
                if (available) {
                    predicates.add(cb.greaterThan(root.get("quantityAvailable"), BigDecimal.ZERO));
                }
            }
            if (qualityGrade != null) {
                predicates.add(cb.equal(root.get("qualityGrade"), qualityGrade));
            }
            if (farmingMethod != null) {
                predicates.add(cb.equal(root.get("farmingMethod"), farmingMethod));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
