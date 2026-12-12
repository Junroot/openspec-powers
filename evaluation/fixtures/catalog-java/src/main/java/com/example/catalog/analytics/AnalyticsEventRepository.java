package com.example.catalog.analytics;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {

    List<AnalyticsEvent> findByStatus(String status);

    long countByStatus(String status);
}
