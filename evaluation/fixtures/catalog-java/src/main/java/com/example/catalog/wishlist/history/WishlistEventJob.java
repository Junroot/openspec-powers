package com.example.catalog.wishlist.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WishlistEventJob {

    private static final Logger log = LoggerFactory.getLogger(WishlistEventJob.class);

    private final WishlistEventService wishlistEventService;

    public WishlistEventJob(WishlistEventService wishlistEventService) {
        this.wishlistEventService = wishlistEventService;
    }

    @Scheduled(cron = "0 33 1 * * *")
    public void run() {
        int touched = wishlistEventService.sweep();
        log.info("Wishlist event sweep touched {} rows", touched);
    }
}
