package com.example.catalog.pricing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RepricingJob {

    private static final Logger log = LoggerFactory.getLogger(RepricingJob.class);

    private final BulkRepricer bulkRepricer;

    public RepricingJob(BulkRepricer bulkRepricer) {
        this.bulkRepricer = bulkRepricer;
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void run() {
        int updated = bulkRepricer.applyMarkup(5);
        log.info("Repriced {} items", updated);
    }
}
