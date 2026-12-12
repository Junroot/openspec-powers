package com.example.catalog.seo.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeoEntrySettingRepository extends JpaRepository<SeoEntrySetting, Long> {

    List<SeoEntrySetting> findByStatus(String status);

    long countByStatus(String status);
}
