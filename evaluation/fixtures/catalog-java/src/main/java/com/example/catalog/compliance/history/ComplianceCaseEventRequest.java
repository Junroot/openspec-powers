package com.example.catalog.compliance.history;

public record ComplianceCaseEventRequest(int rating, String channel, String region, long amountCents, String locale) {
}
