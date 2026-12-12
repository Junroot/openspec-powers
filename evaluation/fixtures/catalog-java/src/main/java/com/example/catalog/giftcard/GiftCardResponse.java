package com.example.catalog.giftcard;

import java.time.Instant;

public record GiftCardResponse(long id, String status, Instant createdAt, String title, long points, int quantity, int attempts, Long itemId) {

    static GiftCardResponse from(GiftCard value) {
        return new GiftCardResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getPoints(), value.getQuantity(), value.getAttempts(), value.getItemId());
    }
}
