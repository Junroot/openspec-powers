package com.example.catalog.recommendation.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationSettingRepository extends JpaRepository<RecommendationSetting, Long> {

    List<RecommendationSetting> findByStatus(String status);

    long countByStatus(String status);
}
