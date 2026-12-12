package com.example.catalog.waitlist;

import java.time.Instant;

public record WaitlistResponse(long id, String status, Instant createdAt, long points, long amountCents, Long customerId, boolean active, long weightGrams) {

    static WaitlistResponse from(Waitlist value) {
        return new WaitlistResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getAmountCents(), value.getCustomerId(), value.isActive(), value.getWeightGrams());
    }
}
