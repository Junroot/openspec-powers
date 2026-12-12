package com.example.catalog.subscription.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionEventRepository extends JpaRepository<SubscriptionEvent, Long> {

    List<SubscriptionEvent> findByStatus(String status);

    long countByStatus(String status);
}
