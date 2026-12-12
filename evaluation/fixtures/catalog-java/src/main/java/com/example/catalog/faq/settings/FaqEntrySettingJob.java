package com.example.catalog.faq.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FaqEntrySettingJob {

    private static final Logger log = LoggerFactory.getLogger(FaqEntrySettingJob.class);

    private final FaqEntrySettingService faqEntrySettingService;

    public FaqEntrySettingJob(FaqEntrySettingService faqEntrySettingService) {
        this.faqEntrySettingService = faqEntrySettingService;
    }

    @Scheduled(cron = "0 23 4 * * *")
    public void run() {
        int touched = faqEntrySettingService.sweep();
        log.info("FAQ entry setting sweep touched {} rows", touched);
    }
}
