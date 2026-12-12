package com.example.catalog.pickup.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickupPointEventRepository extends JpaRepository<PickupPointEvent, Long> {

    List<PickupPointEvent> findByStatus(String status);

    long countByStatus(String status);
}
