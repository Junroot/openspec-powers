package com.example.catalog.notification.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationSettingListener {

    private final NotificationSettingService notificationSettingService;

    public NotificationSettingListener(NotificationSettingService notificationSettingService) {
        this.notificationSettingService = notificationSettingService;
    }

    @KafkaListener(topics = "notifications-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        notificationSettingService.recordEvent(payload);
    }
}
