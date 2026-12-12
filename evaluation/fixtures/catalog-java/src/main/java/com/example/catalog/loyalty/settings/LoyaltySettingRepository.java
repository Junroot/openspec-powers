package com.example.catalog.loyalty.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltySettingRepository extends JpaRepository<LoyaltySetting, Long> {

    List<LoyaltySetting> findByStatus(String status);

    long countByStatus(String status);
}
