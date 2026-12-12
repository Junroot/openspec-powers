package com.example.catalog.affiliate.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffiliateEventRepository extends JpaRepository<AffiliateEvent, Long> {

    List<AffiliateEvent> findByStatus(String status);

    long countByStatus(String status);
}
