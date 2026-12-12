package com.example.catalog.risk.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskScoreSettingRepository extends JpaRepository<RiskScoreSetting, Long> {

    List<RiskScoreSetting> findByStatus(String status);

    long countByStatus(String status);
}
