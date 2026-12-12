package com.example.catalog.campaign.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CampaignSettingJob {

    private static final Logger log = LoggerFactory.getLogger(CampaignSettingJob.class);

    private final CampaignSettingService campaignSettingService;

    public CampaignSettingJob(CampaignSettingService campaignSettingService) {
        this.campaignSettingService = campaignSettingService;
    }

    @Scheduled(cron = "0 44 3 * * *")
    public void run() {
        int touched = campaignSettingService.sweep();
        log.info("Campaign setting sweep touched {} rows", touched);
    }
}
