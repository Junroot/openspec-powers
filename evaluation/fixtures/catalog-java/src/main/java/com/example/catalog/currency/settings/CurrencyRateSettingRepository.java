package com.example.catalog.currency.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurrencyRateSettingRepository extends JpaRepository<CurrencyRateSetting, Long> {

    List<CurrencyRateSetting> findByStatus(String status);

    long countByStatus(String status);
}
