package com.example.catalog.partner.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PartnerSettingListener {

    private final PartnerSettingService partnerSettingService;

    public PartnerSettingListener(PartnerSettingService partnerSettingService) {
        this.partnerSettingService = partnerSettingService;
    }

    @KafkaListener(topics = "partners-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        partnerSettingService.recordEvent(payload);
    }
}
