package com.example.catalog.delivery;

import java.time.Instant;

public record DeliverySlotResponse(long id, String status, Instant createdAt, int quantity, String channel, long weightGrams) {

    static DeliverySlotResponse from(DeliverySlot value) {
        return new DeliverySlotResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getChannel(), value.getWeightGrams());
    }
}
