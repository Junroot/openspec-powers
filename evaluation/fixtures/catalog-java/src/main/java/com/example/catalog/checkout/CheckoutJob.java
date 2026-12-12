package com.example.catalog.checkout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CheckoutJob {

    private static final Logger log = LoggerFactory.getLogger(CheckoutJob.class);

    private final CheckoutService checkoutService;

    public CheckoutJob(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @Scheduled(cron = "0 23 2 * * *")
    public void run() {
        int touched = checkoutService.sweep();
        log.info("Checkout sweep touched {} rows", touched);
    }
}
