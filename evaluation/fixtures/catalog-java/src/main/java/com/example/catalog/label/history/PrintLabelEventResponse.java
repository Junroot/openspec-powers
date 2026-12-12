package com.example.catalog.label.history;

import java.time.Instant;

public record PrintLabelEventResponse(long id, String status, Instant createdAt, int priority, String region, String locale) {

    static PrintLabelEventResponse from(PrintLabelEvent value) {
        return new PrintLabelEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPriority(), value.getRegion(), value.getLocale());
    }
}
