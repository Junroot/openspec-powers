package com.example.catalog.returns.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReturnRequestEventListener {

    private final ReturnRequestEventService returnRequestEventService;

    public ReturnRequestEventListener(ReturnRequestEventService returnRequestEventService) {
        this.returnRequestEventService = returnRequestEventService;
    }

    @KafkaListener(topics = "returns-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        returnRequestEventService.recordEvent(payload);
    }
}
