package com.example.catalog.compare.history;

import java.time.Instant;

public record ComparisonEventResponse(long id, String status, Instant createdAt, String channel, String reason, long amountCents, Long itemId) {

    static ComparisonEventResponse from(ComparisonEvent value) {
        return new ComparisonEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getReason(), value.getAmountCents(), value.getItemId());
    }
}
