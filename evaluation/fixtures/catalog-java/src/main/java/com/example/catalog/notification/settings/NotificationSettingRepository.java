package com.example.catalog.notification.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationSettingRepository extends JpaRepository<NotificationSetting, Long> {

    List<NotificationSetting> findByStatus(String status);

    long countByStatus(String status);
}
