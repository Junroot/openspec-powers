package com.example.catalog.analytics.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyticsEventEventRepository extends JpaRepository<AnalyticsEventEvent, Long> {

    List<AnalyticsEventEvent> findByStatus(String status);

    long countByStatus(String status);
}
