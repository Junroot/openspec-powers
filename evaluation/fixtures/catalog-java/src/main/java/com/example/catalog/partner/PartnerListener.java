package com.example.catalog.partner;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PartnerListener {

    private final PartnerService partnerService;

    public PartnerListener(PartnerService partnerService) {
        this.partnerService = partnerService;
    }

    @KafkaListener(topics = "partners-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        partnerService.recordEvent(payload);
    }
}
