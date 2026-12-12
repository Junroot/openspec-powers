package com.example.catalog.delivery.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliverySlotEventRepository extends JpaRepository<DeliverySlotEvent, Long> {

    List<DeliverySlotEvent> findByStatus(String status);

    long countByStatus(String status);
}
