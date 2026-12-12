package com.example.catalog.audit;

import java.time.Instant;

public record AuditEntryResponse(long id, String status, Instant createdAt, String region, Long customerId, String source) {

    static AuditEntryResponse from(AuditEntry value) {
        return new AuditEntryResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRegion(), value.getCustomerId(), value.getSource());
    }
}
