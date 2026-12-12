package com.example.catalog.referral.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReferralSettingListener {

    private final ReferralSettingService referralSettingService;

    public ReferralSettingListener(ReferralSettingService referralSettingService) {
        this.referralSettingService = referralSettingService;
    }

    @KafkaListener(topics = "referrals-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        referralSettingService.recordEvent(payload);
    }
}
