package com.example.catalog.campaign.history;

import java.time.Instant;

public record CampaignEventResponse(long id, String status, Instant createdAt, String label, String locale, int attempts, long weightGrams) {

    static CampaignEventResponse from(CampaignEvent value) {
        return new CampaignEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getLocale(), value.getAttempts(), value.getWeightGrams());
    }
}
