package com.example.catalog.procurement.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRequestEventRepository extends JpaRepository<PurchaseRequestEvent, Long> {

    List<PurchaseRequestEvent> findByStatus(String status);

    long countByStatus(String status);
}
