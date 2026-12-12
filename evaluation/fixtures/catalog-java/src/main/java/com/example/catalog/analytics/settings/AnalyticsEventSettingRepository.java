package com.example.catalog.analytics.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyticsEventSettingRepository extends JpaRepository<AnalyticsEventSetting, Long> {

    List<AnalyticsEventSetting> findByStatus(String status);

    long countByStatus(String status);
}
