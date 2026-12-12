package com.example.catalog.referral.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralSettingRepository extends JpaRepository<ReferralSetting, Long> {

    List<ReferralSetting> findByStatus(String status);

    long countByStatus(String status);
}
