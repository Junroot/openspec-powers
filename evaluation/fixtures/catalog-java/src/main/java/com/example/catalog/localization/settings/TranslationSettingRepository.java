package com.example.catalog.localization.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationSettingRepository extends JpaRepository<TranslationSetting, Long> {

    List<TranslationSetting> findByStatus(String status);

    long countByStatus(String status);
}
