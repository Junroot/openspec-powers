package com.example.catalog.referral;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReferralListener {

    private final ReferralService referralService;

    public ReferralListener(ReferralService referralService) {
        this.referralService = referralService;
    }

    @KafkaListener(topics = "referrals-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        referralService.recordEvent(payload);
    }
}
