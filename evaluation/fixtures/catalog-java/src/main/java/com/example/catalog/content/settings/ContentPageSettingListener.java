package com.example.catalog.content.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ContentPageSettingListener {

    private final ContentPageSettingService contentPageSettingService;

    public ContentPageSettingListener(ContentPageSettingService contentPageSettingService) {
        this.contentPageSettingService = contentPageSettingService;
    }

    @KafkaListener(topics = "content-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        contentPageSettingService.recordEvent(payload);
    }
}
