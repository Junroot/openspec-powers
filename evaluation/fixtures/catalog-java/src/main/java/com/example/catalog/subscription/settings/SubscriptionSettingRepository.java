package com.example.catalog.subscription.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionSettingRepository extends JpaRepository<SubscriptionSetting, Long> {

    List<SubscriptionSetting> findByStatus(String status);

    long countByStatus(String status);
}
