package com.example.catalog.campaign.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignEventRepository extends JpaRepository<CampaignEvent, Long> {

    List<CampaignEvent> findByStatus(String status);

    long countByStatus(String status);
}
