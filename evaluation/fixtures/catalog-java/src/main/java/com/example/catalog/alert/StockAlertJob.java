package com.example.catalog.alert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StockAlertJob {

    private static final Logger log = LoggerFactory.getLogger(StockAlertJob.class);

    private final StockAlertService stockAlertService;

    public StockAlertJob(StockAlertService stockAlertService) {
        this.stockAlertService = stockAlertService;
    }

    @Scheduled(cron = "0 9 4 * * *")
    public void run() {
        int touched = stockAlertService.sweep();
        log.info("Stock alert sweep touched {} rows", touched);
    }
}
