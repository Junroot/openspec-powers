package com.example.catalog.risk;

import java.time.Instant;

public record RiskScoreResponse(long id, String status, Instant createdAt, String title, int quantity, String reason, int attempts, long weightGrams) {

    static RiskScoreResponse from(RiskScore value) {
        return new RiskScoreResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getQuantity(), value.getReason(), value.getAttempts(), value.getWeightGrams());
    }
}
