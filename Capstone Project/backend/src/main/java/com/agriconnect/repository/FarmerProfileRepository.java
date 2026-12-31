package com.agriconnect.repository;

import com.agriconnect.entity.FarmerProfile;
import com.agriconnect.entity.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, Long> {
    Optional<FarmerProfile> findByUserId(Long userId);
    long countByVerificationStatus(VerificationStatus status);

    @Query("SELECT f FROM FarmerProfile f JOIN f.user u WHERE u.active = true AND " +
            "(:status IS NULL OR f.verificationStatus = :status) AND " +
            "(:state IS NULL OR LOWER(f.state) = LOWER(:state)) AND " +
            "(:search IS NULL OR LOWER(f.farmName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            " OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            " OR LOWER(f.district) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<FarmerProfile> searchFarmers(@Param("status") VerificationStatus status,
                                      @Param("state") String state,
                                      @Param("search") String search,
                                      Pageable pageable);
}
