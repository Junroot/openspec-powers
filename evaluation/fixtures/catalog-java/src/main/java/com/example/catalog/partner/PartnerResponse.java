package com.example.catalog.partner;

import java.time.Instant;

public record PartnerResponse(long id, String status, Instant createdAt, String title, int rating, String region, String reference) {

    static PartnerResponse from(Partner value) {
        return new PartnerResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRating(), value.getRegion(), value.getReference());
    }
}
