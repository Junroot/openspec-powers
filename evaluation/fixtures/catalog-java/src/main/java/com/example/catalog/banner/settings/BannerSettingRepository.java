package com.example.catalog.banner.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerSettingRepository extends JpaRepository<BannerSetting, Long> {

    List<BannerSetting> findByStatus(String status);

    long countByStatus(String status);
}
