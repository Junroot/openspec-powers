package com.example.catalog.campaign.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignSettingRepository extends JpaRepository<CampaignSetting, Long> {

    List<CampaignSetting> findByStatus(String status);

    long countByStatus(String status);
}
