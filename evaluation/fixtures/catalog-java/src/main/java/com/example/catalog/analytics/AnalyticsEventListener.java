package com.example.catalog.analytics;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventListener {

    private final AnalyticsEventService analyticsEventService;

    public AnalyticsEventListener(AnalyticsEventService analyticsEventService) {
        this.analyticsEventService = analyticsEventService;
    }

    @KafkaListener(topics = "analytics-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        analyticsEventService.recordEvent(payload);
    }
}
