package com.example.catalog.notification.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationSettingJob {

    private static final Logger log = LoggerFactory.getLogger(NotificationSettingJob.class);

    private final NotificationSettingService notificationSettingService;

    public NotificationSettingJob(NotificationSettingService notificationSettingService) {
        this.notificationSettingService = notificationSettingService;
    }

    @Scheduled(cron = "0 52 0 * * *")
    public void run() {
        int touched = notificationSettingService.sweep();
        log.info("Notification setting sweep touched {} rows", touched);
    }
}
