package com.example.catalog.returns.history;

import java.time.Instant;

public record ReturnRequestEventResponse(long id, String status, Instant createdAt, long points, String label, int priority, boolean active, String source) {

    static ReturnRequestEventResponse from(ReturnRequestEvent value) {
        return new ReturnRequestEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getLabel(), value.getPriority(), value.isActive(), value.getSource());
    }
}
