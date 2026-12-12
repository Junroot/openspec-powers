package com.example.catalog.procurement.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRequestSettingRepository extends JpaRepository<PurchaseRequestSetting, Long> {

    List<PurchaseRequestSetting> findByStatus(String status);

    long countByStatus(String status);
}
