package com.example.catalog.risk.settings;

import java.time.Instant;

public record RiskScoreSettingResponse(long id, String status, Instant createdAt, String title, String channel, String reference) {

    static RiskScoreSettingResponse from(RiskScoreSetting value) {
        return new RiskScoreSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getChannel(), value.getReference());
    }
}
