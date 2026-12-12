package com.example.catalog.affiliate.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffiliateSettingRepository extends JpaRepository<AffiliateSetting, Long> {

    List<AffiliateSetting> findByStatus(String status);

    long countByStatus(String status);
}
