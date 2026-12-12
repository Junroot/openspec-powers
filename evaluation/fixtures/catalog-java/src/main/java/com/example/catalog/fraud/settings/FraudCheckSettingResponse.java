package com.example.catalog.fraud.settings;

import java.time.Instant;

public record FraudCheckSettingResponse(long id, String status, Instant createdAt, String title, long points, String label, String region, String reason) {

    static FraudCheckSettingResponse from(FraudCheckSetting value) {
        return new FraudCheckSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getPoints(), value.getLabel(), value.getRegion(), value.getReason());
    }
}
