package com.example.catalog.seo.history;

import java.time.Instant;

public record SeoEntryEventResponse(long id, String status, Instant createdAt, long points, String label, String region, String locale) {

    static SeoEntryEventResponse from(SeoEntryEvent value) {
        return new SeoEntryEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getLabel(), value.getRegion(), value.getLocale());
    }
}
