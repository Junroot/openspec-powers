package com.example.catalog.seo;

import java.time.Instant;

public record SeoEntryResponse(long id, String status, Instant createdAt, String title, String label, String channel, long amountCents, Long customerId) {

    static SeoEntryResponse from(SeoEntry value) {
        return new SeoEntryResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getLabel(), value.getChannel(), value.getAmountCents(), value.getCustomerId());
    }
}
