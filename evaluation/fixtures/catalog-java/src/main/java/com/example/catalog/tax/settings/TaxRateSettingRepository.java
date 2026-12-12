package com.example.catalog.tax.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRateSettingRepository extends JpaRepository<TaxRateSetting, Long> {

    List<TaxRateSetting> findByStatus(String status);

    long countByStatus(String status);
}
