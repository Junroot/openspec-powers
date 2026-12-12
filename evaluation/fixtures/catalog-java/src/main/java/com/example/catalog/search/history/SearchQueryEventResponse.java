package com.example.catalog.search.history;

import java.time.Instant;

public record SearchQueryEventResponse(long id, String status, Instant createdAt, int rating, String label, String channel, long amountCents, boolean active, Long itemId) {

    static SearchQueryEventResponse from(SearchQueryEvent value) {
        return new SearchQueryEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getLabel(), value.getChannel(), value.getAmountCents(), value.isActive(), value.getItemId());
    }
}
