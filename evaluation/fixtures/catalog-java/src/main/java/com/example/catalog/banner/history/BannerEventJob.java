package com.example.catalog.banner.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BannerEventJob {

    private static final Logger log = LoggerFactory.getLogger(BannerEventJob.class);

    private final BannerEventService bannerEventService;

    public BannerEventJob(BannerEventService bannerEventService) {
        this.bannerEventService = bannerEventService;
    }

    @Scheduled(cron = "0 18 2 * * *")
    public void run() {
        int touched = bannerEventService.sweep();
        log.info("Banner event sweep touched {} rows", touched);
    }
}
