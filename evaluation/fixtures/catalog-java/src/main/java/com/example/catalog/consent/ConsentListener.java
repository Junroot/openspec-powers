package com.example.catalog.consent;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConsentListener {

    private final ConsentService consentService;

    public ConsentListener(ConsentService consentService) {
        this.consentService = consentService;
    }

    @KafkaListener(topics = "consents-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        consentService.recordEvent(payload);
    }
}
