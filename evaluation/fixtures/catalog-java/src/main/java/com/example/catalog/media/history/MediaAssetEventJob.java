package com.example.catalog.media.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MediaAssetEventJob {

    private static final Logger log = LoggerFactory.getLogger(MediaAssetEventJob.class);

    private final MediaAssetEventService mediaAssetEventService;

    public MediaAssetEventJob(MediaAssetEventService mediaAssetEventService) {
        this.mediaAssetEventService = mediaAssetEventService;
    }

    @Scheduled(cron = "0 55 0 * * *")
    public void run() {
        int touched = mediaAssetEventService.sweep();
        log.info("Media asset event sweep touched {} rows", touched);
    }
}
