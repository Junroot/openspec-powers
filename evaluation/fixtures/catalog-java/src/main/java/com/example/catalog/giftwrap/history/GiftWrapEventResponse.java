package com.example.catalog.giftwrap.history;

import java.time.Instant;

public record GiftWrapEventResponse(long id, String status, Instant createdAt, String note, int priority, Long customerId, int attempts, long weightGrams, Long itemId) {

    static GiftWrapEventResponse from(GiftWrapEvent value) {
        return new GiftWrapEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getPriority(), value.getCustomerId(), value.getAttempts(), value.getWeightGrams(), value.getItemId());
    }
}
