package com.example.catalog.compliance;

import java.time.Instant;

public record ComplianceCaseResponse(long id, String status, Instant createdAt, long points, String channel, long amountCents) {

    static ComplianceCaseResponse from(ComplianceCase value) {
        return new ComplianceCaseResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getChannel(), value.getAmountCents());
    }
}
