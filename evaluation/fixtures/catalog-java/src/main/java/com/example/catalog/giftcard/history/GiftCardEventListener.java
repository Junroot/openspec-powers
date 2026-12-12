package com.example.catalog.giftcard.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class GiftCardEventListener {

    private final GiftCardEventService giftCardEventService;

    public GiftCardEventListener(GiftCardEventService giftCardEventService) {
        this.giftCardEventService = giftCardEventService;
    }

    @KafkaListener(topics = "gift-cards-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        giftCardEventService.recordEvent(payload);
    }
}
