package com.example.catalog.support.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SupportTicketEventListener {

    private final SupportTicketEventService supportTicketEventService;

    public SupportTicketEventListener(SupportTicketEventService supportTicketEventService) {
        this.supportTicketEventService = supportTicketEventService;
    }

    @KafkaListener(topics = "support-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        supportTicketEventService.recordEvent(payload);
    }
}
