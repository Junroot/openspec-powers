package com.example.catalog.loyalty.history;

import java.time.Instant;

public record LoyaltyEventResponse(long id, String status, Instant createdAt, String title, String note, String reference, Long itemId) {

    static LoyaltyEventResponse from(LoyaltyEvent value) {
        return new LoyaltyEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getNote(), value.getReference(), value.getItemId());
    }
}
