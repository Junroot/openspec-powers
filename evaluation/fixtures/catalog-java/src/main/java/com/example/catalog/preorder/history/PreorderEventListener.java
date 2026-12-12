package com.example.catalog.preorder.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PreorderEventListener {

    private final PreorderEventService preorderEventService;

    public PreorderEventListener(PreorderEventService preorderEventService) {
        this.preorderEventService = preorderEventService;
    }

    @KafkaListener(topics = "preorders-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        preorderEventService.recordEvent(payload);
    }
}
