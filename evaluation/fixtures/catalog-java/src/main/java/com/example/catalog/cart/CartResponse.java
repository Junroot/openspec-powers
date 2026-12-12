package com.example.catalog.cart;

import java.time.Instant;

public record CartResponse(long id, String status, Instant createdAt, String title, int rating, long amountCents, String reference, long weightGrams) {

    static CartResponse from(Cart value) {
        return new CartResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRating(), value.getAmountCents(), value.getReference(), value.getWeightGrams());
    }
}
