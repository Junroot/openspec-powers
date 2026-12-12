package com.example.catalog.campaign.settings;

import java.time.Instant;

public record CampaignSettingResponse(long id, String status, Instant createdAt, String title, boolean active, long weightGrams) {

    static CampaignSettingResponse from(CampaignSetting value) {
        return new CampaignSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.isActive(), value.getWeightGrams());
    }
}
