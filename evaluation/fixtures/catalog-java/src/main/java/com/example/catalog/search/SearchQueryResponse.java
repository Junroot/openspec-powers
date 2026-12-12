package com.example.catalog.search;

import java.time.Instant;

public record SearchQueryResponse(long id, String status, Instant createdAt, String note, String label, boolean active, Long itemId) {

    static SearchQueryResponse from(SearchQuery value) {
        return new SearchQueryResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getLabel(), value.isActive(), value.getItemId());
    }
}
