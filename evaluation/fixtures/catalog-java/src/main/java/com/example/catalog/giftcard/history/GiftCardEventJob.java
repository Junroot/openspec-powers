package com.example.catalog.giftcard.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GiftCardEventJob {

    private static final Logger log = LoggerFactory.getLogger(GiftCardEventJob.class);

    private final GiftCardEventService giftCardEventService;

    public GiftCardEventJob(GiftCardEventService giftCardEventService) {
        this.giftCardEventService = giftCardEventService;
    }

    @Scheduled(cron = "0 43 0 * * *")
    public void run() {
        int touched = giftCardEventService.sweep();
        log.info("Gift card event sweep touched {} rows", touched);
    }
}
