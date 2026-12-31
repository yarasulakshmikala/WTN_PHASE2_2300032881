package com.agriconnect.repository;

import com.agriconnect.entity.User;
import com.agriconnect.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhone(String phone);
    long countByRole(Role role);

    @Query("SELECT u FROM User u WHERE " +
            "(:role IS NULL OR u.role = :role) AND " +
            "(:active IS NULL OR u.active = :active) AND " +
            "(:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            " OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
            " OR u.phone LIKE CONCAT('%', :search, '%'))")
    Page<User> searchUsers(@Param("role") Role role,
                           @Param("active") Boolean active,
                           @Param("search") String search,
                           Pageable pageable);
}
