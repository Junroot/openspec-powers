package com.example.catalog.label;

import java.time.Instant;

public record PrintLabelResponse(long id, String status, Instant createdAt, String label, boolean active, int attempts, String source) {

    static PrintLabelResponse from(PrintLabel value) {
        return new PrintLabelResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.isActive(), value.getAttempts(), value.getSource());
    }
}
