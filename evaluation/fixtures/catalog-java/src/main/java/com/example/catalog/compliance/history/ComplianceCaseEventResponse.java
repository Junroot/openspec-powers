package com.example.catalog.compliance.history;

import java.time.Instant;

public record ComplianceCaseEventResponse(long id, String status, Instant createdAt, int rating, String channel, String region, long amountCents, String locale) {

    static ComplianceCaseEventResponse from(ComplianceCaseEvent value) {
        return new ComplianceCaseEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getChannel(), value.getRegion(), value.getAmountCents(), value.getLocale());
    }
}
