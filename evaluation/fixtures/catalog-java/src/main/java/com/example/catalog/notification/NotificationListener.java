package com.example.catalog.notification;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private final NotificationService notificationService;

    public NotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "notifications-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        notificationService.recordEvent(payload);
    }
}
