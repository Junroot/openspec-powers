package com.example.catalog.risk.history;

import java.time.Instant;

public record RiskScoreEventResponse(long id, String status, Instant createdAt, long points, int quantity, String label, boolean active) {

    static RiskScoreEventResponse from(RiskScoreEvent value) {
        return new RiskScoreEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getQuantity(), value.getLabel(), value.isActive());
    }
}
