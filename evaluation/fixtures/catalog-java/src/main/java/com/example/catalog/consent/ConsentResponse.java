package com.example.catalog.consent;

import java.time.Instant;

public record ConsentResponse(long id, String status, Instant createdAt, String region, Long customerId, String source, long weightGrams, Long itemId) {

    static ConsentResponse from(Consent value) {
        return new ConsentResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRegion(), value.getCustomerId(), value.getSource(), value.getWeightGrams(), value.getItemId());
    }
}
