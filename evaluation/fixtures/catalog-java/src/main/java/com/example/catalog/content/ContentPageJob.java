package com.example.catalog.content;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ContentPageJob {

    private static final Logger log = LoggerFactory.getLogger(ContentPageJob.class);

    private final ContentPageService contentPageService;

    public ContentPageJob(ContentPageService contentPageService) {
        this.contentPageService = contentPageService;
    }

    @Scheduled(cron = "0 16 3 * * *")
    public void run() {
        int touched = contentPageService.sweep();
        log.info("Content page sweep touched {} rows", touched);
    }
}
