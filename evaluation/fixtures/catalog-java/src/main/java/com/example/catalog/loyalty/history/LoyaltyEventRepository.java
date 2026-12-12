package com.example.catalog.loyalty.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyEventRepository extends JpaRepository<LoyaltyEvent, Long> {

    List<LoyaltyEvent> findByStatus(String status);

    long countByStatus(String status);
}
