package com.example.catalog.currency;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CurrencyRateJob {

    private static final Logger log = LoggerFactory.getLogger(CurrencyRateJob.class);

    private final CurrencyRateService currencyRateService;

    public CurrencyRateJob(CurrencyRateService currencyRateService) {
        this.currencyRateService = currencyRateService;
    }

    @Scheduled(cron = "0 58 0 * * *")
    public void run() {
        int touched = currencyRateService.sweep();
        log.info("Currency rate sweep touched {} rows", touched);
    }
}
