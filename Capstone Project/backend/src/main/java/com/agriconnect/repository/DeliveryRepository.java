package com.agriconnect.repository;

import com.agriconnect.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findBySellerOrderId(Long sellerOrderId);
    Optional<Delivery> findByTrackingNumber(String trackingNumber);
}
