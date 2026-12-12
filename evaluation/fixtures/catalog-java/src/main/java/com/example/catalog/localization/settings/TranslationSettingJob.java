package com.example.catalog.localization.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TranslationSettingJob {

    private static final Logger log = LoggerFactory.getLogger(TranslationSettingJob.class);

    private final TranslationSettingService translationSettingService;

    public TranslationSettingJob(TranslationSettingService translationSettingService) {
        this.translationSettingService = translationSettingService;
    }

    @Scheduled(cron = "0 44 2 * * *")
    public void run() {
        int touched = translationSettingService.sweep();
        log.info("Translation setting sweep touched {} rows", touched);
    }
}
