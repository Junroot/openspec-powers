package com.example.catalog.delivery.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DeliverySlotEventListener {

    private final DeliverySlotEventService deliverySlotEventService;

    public DeliverySlotEventListener(DeliverySlotEventService deliverySlotEventService) {
        this.deliverySlotEventService = deliverySlotEventService;
    }

    @KafkaListener(topics = "delivery-slots-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        deliverySlotEventService.recordEvent(payload);
    }
}
