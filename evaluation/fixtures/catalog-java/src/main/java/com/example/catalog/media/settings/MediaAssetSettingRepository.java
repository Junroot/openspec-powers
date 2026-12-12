package com.example.catalog.media.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaAssetSettingRepository extends JpaRepository<MediaAssetSetting, Long> {

    List<MediaAssetSetting> findByStatus(String status);

    long countByStatus(String status);
}
