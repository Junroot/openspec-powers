package com.example.catalog.risk.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RiskScoreEventListener {

    private final RiskScoreEventService riskScoreEventService;

    public RiskScoreEventListener(RiskScoreEventService riskScoreEventService) {
        this.riskScoreEventService = riskScoreEventService;
    }

    @KafkaListener(topics = "risk-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        riskScoreEventService.recordEvent(payload);
    }
}
