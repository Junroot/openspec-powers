package com.example.catalog.label.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PrintLabelEventJob {

    private static final Logger log = LoggerFactory.getLogger(PrintLabelEventJob.class);

    private final PrintLabelEventService printLabelEventService;

    public PrintLabelEventJob(PrintLabelEventService printLabelEventService) {
        this.printLabelEventService = printLabelEventService;
    }

    @Scheduled(cron = "0 41 3 * * *")
    public void run() {
        int touched = printLabelEventService.sweep();
        log.info("Print label event sweep touched {} rows", touched);
    }
}
