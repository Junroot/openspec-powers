package com.example.catalog.featureflag.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureFlagSettingRepository extends JpaRepository<FeatureFlagSetting, Long> {

    List<FeatureFlagSetting> findByStatus(String status);

    long countByStatus(String status);
}
