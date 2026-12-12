package com.example.catalog.seo.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SeoEntrySettingJob {

    private static final Logger log = LoggerFactory.getLogger(SeoEntrySettingJob.class);

    private final SeoEntrySettingService seoEntrySettingService;

    public SeoEntrySettingJob(SeoEntrySettingService seoEntrySettingService) {
        this.seoEntrySettingService = seoEntrySettingService;
    }

    @Scheduled(cron = "0 37 4 * * *")
    public void run() {
        int touched = seoEntrySettingService.sweep();
        log.info("SEO entry setting sweep touched {} rows", touched);
    }
}
