package com.example.catalog.fraud.history;

import java.time.Instant;

public record FraudCheckEventResponse(long id, String status, Instant createdAt, String title, String note, boolean active) {

    static FraudCheckEventResponse from(FraudCheckEvent value) {
        return new FraudCheckEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getNote(), value.isActive());
    }
}
