package com.example.catalog.pickup;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickupPointRepository extends JpaRepository<PickupPoint, Long> {

    List<PickupPoint> findByStatus(String status);

    long countByStatus(String status);
}
