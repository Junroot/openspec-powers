package com.example.catalog.campaign;

import java.time.Instant;

public record CampaignResponse(long id, String status, Instant createdAt, String note, String reason, boolean active, String locale, long weightGrams) {

    static CampaignResponse from(Campaign value) {
        return new CampaignResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getReason(), value.isActive(), value.getLocale(), value.getWeightGrams());
    }
}
