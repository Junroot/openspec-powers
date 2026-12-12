package com.example.catalog.faq.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaqEntrySettingRepository extends JpaRepository<FaqEntrySetting, Long> {

    List<FaqEntrySetting> findByStatus(String status);

    long countByStatus(String status);
}
