package com.example.catalog.notification.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationEventRepository extends JpaRepository<NotificationEvent, Long> {

    List<NotificationEvent> findByStatus(String status);

    long countByStatus(String status);
}
