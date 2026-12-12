package com.example.catalog.delivery;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliverySlotRepository extends JpaRepository<DeliverySlot, Long> {

    List<DeliverySlot> findByStatus(String status);

    long countByStatus(String status);
}
