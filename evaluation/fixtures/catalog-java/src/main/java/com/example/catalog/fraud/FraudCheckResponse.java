package com.example.catalog.fraud;

import java.time.Instant;

public record FraudCheckResponse(long id, String status, Instant createdAt, String channel, String region, String locale, String source) {

    static FraudCheckResponse from(FraudCheck value) {
        return new FraudCheckResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getRegion(), value.getLocale(), value.getSource());
    }
}
