package com.example.catalog.fraud.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudCheckSettingRepository extends JpaRepository<FraudCheckSetting, Long> {

    List<FraudCheckSetting> findByStatus(String status);

    long countByStatus(String status);
}
