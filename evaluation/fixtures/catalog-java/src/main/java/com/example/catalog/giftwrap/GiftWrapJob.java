package com.example.catalog.giftwrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GiftWrapJob {

    private static final Logger log = LoggerFactory.getLogger(GiftWrapJob.class);

    private final GiftWrapService giftWrapService;

    public GiftWrapJob(GiftWrapService giftWrapService) {
        this.giftWrapService = giftWrapService;
    }

    @Scheduled(cron = "0 57 5 * * *")
    public void run() {
        int touched = giftWrapService.sweep();
        log.info("Gift wrap sweep touched {} rows", touched);
    }
}
