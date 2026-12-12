package com.example.catalog.bundle;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BundleListener {

    private final BundleService bundleService;

    public BundleListener(BundleService bundleService) {
        this.bundleService = bundleService;
    }

    @KafkaListener(topics = "bundles-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        bundleService.recordEvent(payload);
    }
}
