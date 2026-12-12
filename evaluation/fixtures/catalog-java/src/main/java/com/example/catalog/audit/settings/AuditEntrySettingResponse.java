package com.example.catalog.audit.settings;

import java.time.Instant;

public record AuditEntrySettingResponse(long id, String status, Instant createdAt, int rating, String region, String reason, long weightGrams) {

    static AuditEntrySettingResponse from(AuditEntrySetting value) {
        return new AuditEntrySettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getRegion(), value.getReason(), value.getWeightGrams());
    }
}
