package com.example.catalog.membership.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MembershipEventListener {

    private final MembershipEventService membershipEventService;

    public MembershipEventListener(MembershipEventService membershipEventService) {
        this.membershipEventService = membershipEventService;
    }

    @KafkaListener(topics = "memberships-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        membershipEventService.recordEvent(payload);
    }
}
