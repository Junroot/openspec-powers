package com.example.catalog.support.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketSettingRepository extends JpaRepository<SupportTicketSetting, Long> {

    List<SupportTicketSetting> findByStatus(String status);

    long countByStatus(String status);
}
