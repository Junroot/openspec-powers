package com.example.catalog.preorder;

import java.time.Instant;

public record PreorderResponse(long id, String status, Instant createdAt, String label, String reason, int attempts, String source) {

    static PreorderResponse from(Preorder value) {
        return new PreorderResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getReason(), value.getAttempts(), value.getSource());
    }
}
