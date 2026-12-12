package com.example.catalog.giftwrap;

import java.time.Instant;

public record GiftWrapResponse(long id, String status, Instant createdAt, int rating, String channel, long weightGrams, Long itemId) {

    static GiftWrapResponse from(GiftWrap value) {
        return new GiftWrapResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getChannel(), value.getWeightGrams(), value.getItemId());
    }
}
