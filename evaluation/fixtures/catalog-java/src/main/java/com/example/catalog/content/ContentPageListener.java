package com.example.catalog.content;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ContentPageListener {

    private final ContentPageService contentPageService;

    public ContentPageListener(ContentPageService contentPageService) {
        this.contentPageService = contentPageService;
    }

    @KafkaListener(topics = "content-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        contentPageService.recordEvent(payload);
    }
}
