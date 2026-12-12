package com.example.catalog.audit.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntrySettingRepository extends JpaRepository<AuditEntrySetting, Long> {

    List<AuditEntrySetting> findByStatus(String status);

    long countByStatus(String status);
}
