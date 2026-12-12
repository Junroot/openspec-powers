package com.example.catalog.tax.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TaxRateSettingJob {

    private static final Logger log = LoggerFactory.getLogger(TaxRateSettingJob.class);

    private final TaxRateSettingService taxRateSettingService;

    public TaxRateSettingJob(TaxRateSettingService taxRateSettingService) {
        this.taxRateSettingService = taxRateSettingService;
    }

    @Scheduled(cron = "0 37 3 * * *")
    public void run() {
        int touched = taxRateSettingService.sweep();
        log.info("Tax rate setting sweep touched {} rows", touched);
    }
}
