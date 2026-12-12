package com.example.catalog.marketplace.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ListingEventListener {

    private final ListingEventService listingEventService;

    public ListingEventListener(ListingEventService listingEventService) {
        this.listingEventService = listingEventService;
    }

    @KafkaListener(topics = "marketplace-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        listingEventService.recordEvent(payload);
    }
}
