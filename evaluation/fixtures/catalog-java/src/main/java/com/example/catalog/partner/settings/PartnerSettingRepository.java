package com.example.catalog.partner.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerSettingRepository extends JpaRepository<PartnerSetting, Long> {

    List<PartnerSetting> findByStatus(String status);

    long countByStatus(String status);
}
