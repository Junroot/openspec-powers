package com.example.catalog.storefront.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorefrontSettingRepository extends JpaRepository<StorefrontSetting, Long> {

    List<StorefrontSetting> findByStatus(String status);

    long countByStatus(String status);
}
