package com.example.catalog.delivery.history;

import java.time.Instant;

public record DeliverySlotEventResponse(long id, String status, Instant createdAt, String title, int rating, int quantity, String label, String source, Long itemId) {

    static DeliverySlotEventResponse from(DeliverySlotEvent value) {
        return new DeliverySlotEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRating(), value.getQuantity(), value.getLabel(), value.getSource(), value.getItemId());
    }
}
