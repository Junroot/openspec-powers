package com.example.catalog.giftcard.history;

import java.time.Instant;

public record GiftCardEventResponse(long id, String status, Instant createdAt, long amountCents, String source, long weightGrams, Long itemId) {

    static GiftCardEventResponse from(GiftCardEvent value) {
        return new GiftCardEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getAmountCents(), value.getSource(), value.getWeightGrams(), value.getItemId());
    }
}
