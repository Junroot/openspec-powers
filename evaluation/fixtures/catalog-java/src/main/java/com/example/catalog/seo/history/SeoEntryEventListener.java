package com.example.catalog.seo.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SeoEntryEventListener {

    private final SeoEntryEventService seoEntryEventService;

    public SeoEntryEventListener(SeoEntryEventService seoEntryEventService) {
        this.seoEntryEventService = seoEntryEventService;
    }

    @KafkaListener(topics = "seo-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        seoEntryEventService.recordEvent(payload);
    }
}
