package com.example.catalog.pickup;

import java.time.Instant;

public record PickupPointResponse(long id, String status, Instant createdAt, Long customerId, boolean active, String locale, long weightGrams, Long itemId) {

    static PickupPointResponse from(PickupPoint value) {
        return new PickupPointResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getCustomerId(), value.isActive(), value.getLocale(), value.getWeightGrams(), value.getItemId());
    }
}
