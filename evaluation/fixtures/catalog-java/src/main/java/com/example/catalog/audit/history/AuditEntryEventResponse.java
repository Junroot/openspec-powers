package com.example.catalog.audit.history;

import java.time.Instant;

public record AuditEntryEventResponse(long id, String status, Instant createdAt, String title, int quantity, String reason, String reference, String source) {

    static AuditEntryEventResponse from(AuditEntryEvent value) {
        return new AuditEntryEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getQuantity(), value.getReason(), value.getReference(), value.getSource());
    }
}
