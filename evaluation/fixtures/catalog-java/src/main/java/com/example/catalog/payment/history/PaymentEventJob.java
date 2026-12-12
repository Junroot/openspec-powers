package com.example.catalog.payment.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventJob {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventJob.class);

    private final PaymentEventService paymentEventService;

    public PaymentEventJob(PaymentEventService paymentEventService) {
        this.paymentEventService = paymentEventService;
    }

    @Scheduled(cron = "0 40 5 * * *")
    public void run() {
        int touched = paymentEventService.sweep();
        log.info("Payment event sweep touched {} rows", touched);
    }
}
