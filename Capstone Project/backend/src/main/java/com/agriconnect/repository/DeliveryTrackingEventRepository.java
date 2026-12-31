package com.agriconnect.repository;

import com.agriconnect.entity.DeliveryTrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryTrackingEventRepository extends JpaRepository<DeliveryTrackingEvent, Long> {
    List<DeliveryTrackingEvent> findByDeliveryIdOrderByEventTimeAscIdAsc(Long deliveryId);
}
