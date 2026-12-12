package com.example.catalog.affiliate.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AffiliateSettingJob {

    private static final Logger log = LoggerFactory.getLogger(AffiliateSettingJob.class);

    private final AffiliateSettingService affiliateSettingService;

    public AffiliateSettingJob(AffiliateSettingService affiliateSettingService) {
        this.affiliateSettingService = affiliateSettingService;
    }

    @Scheduled(cron = "0 57 4 * * *")
    public void run() {
        int touched = affiliateSettingService.sweep();
        log.info("Affiliate setting sweep touched {} rows", touched);
    }
}
