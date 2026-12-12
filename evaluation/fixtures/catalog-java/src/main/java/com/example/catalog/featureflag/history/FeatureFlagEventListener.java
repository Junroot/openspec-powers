package com.example.catalog.featureflag.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class FeatureFlagEventListener {

    private final FeatureFlagEventService featureFlagEventService;

    public FeatureFlagEventListener(FeatureFlagEventService featureFlagEventService) {
        this.featureFlagEventService = featureFlagEventService;
    }

    @KafkaListener(topics = "feature-flags-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        featureFlagEventService.recordEvent(payload);
    }
}
