package com.example.catalog.referral.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReferralSettingJob {

    private static final Logger log = LoggerFactory.getLogger(ReferralSettingJob.class);

    private final ReferralSettingService referralSettingService;

    public ReferralSettingJob(ReferralSettingService referralSettingService) {
        this.referralSettingService = referralSettingService;
    }

    @Scheduled(cron = "0 43 2 * * *")
    public void run() {
        int touched = referralSettingService.sweep();
        log.info("Referral setting sweep touched {} rows", touched);
    }
}
