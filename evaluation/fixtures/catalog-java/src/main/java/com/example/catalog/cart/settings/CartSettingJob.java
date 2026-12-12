package com.example.catalog.cart.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CartSettingJob {

    private static final Logger log = LoggerFactory.getLogger(CartSettingJob.class);

    private final CartSettingService cartSettingService;

    public CartSettingJob(CartSettingService cartSettingService) {
        this.cartSettingService = cartSettingService;
    }

    @Scheduled(cron = "0 28 4 * * *")
    public void run() {
        int touched = cartSettingService.sweep();
        log.info("Cart setting sweep touched {} rows", touched);
    }
}
