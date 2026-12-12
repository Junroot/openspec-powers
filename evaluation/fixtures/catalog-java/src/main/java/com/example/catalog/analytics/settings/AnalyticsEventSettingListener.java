package com.example.catalog.analytics.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventSettingListener {

    private final AnalyticsEventSettingService analyticsEventSettingService;

    public AnalyticsEventSettingListener(AnalyticsEventSettingService analyticsEventSettingService) {
        this.analyticsEventSettingService = analyticsEventSettingService;
    }

    @KafkaListener(topics = "analytics-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        analyticsEventSettingService.recordEvent(payload);
    }
}
