package com.example.catalog.returns;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReturnRequestJob {

    private static final Logger log = LoggerFactory.getLogger(ReturnRequestJob.class);

    private final ReturnRequestService returnRequestService;

    public ReturnRequestJob(ReturnRequestService returnRequestService) {
        this.returnRequestService = returnRequestService;
    }

    @Scheduled(cron = "0 44 3 * * *")
    public void run() {
        int touched = returnRequestService.sweep();
        log.info("Return request sweep touched {} rows", touched);
    }
}
