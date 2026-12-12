package com.example.catalog.content.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentPageSettingRepository extends JpaRepository<ContentPageSetting, Long> {

    List<ContentPageSetting> findByStatus(String status);

    long countByStatus(String status);
}
