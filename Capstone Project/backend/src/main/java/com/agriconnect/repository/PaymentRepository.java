package com.agriconnect.repository;

import com.agriconnect.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrderIdOrderByCreatedAtDesc(Long orderId);
    Optional<Payment> findByTransactionReference(String transactionReference);
    Page<Payment> findByOrderBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);
    List<Payment> findTop10ByOrderByCreatedAtDesc();
}
