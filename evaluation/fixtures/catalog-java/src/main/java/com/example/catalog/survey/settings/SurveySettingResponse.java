package com.example.catalog.survey.settings;

import java.time.Instant;

public record SurveySettingResponse(long id, String status, Instant createdAt, String reason, boolean active, String reference, int attempts) {

    static SurveySettingResponse from(SurveySetting value) {
        return new SurveySettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getReason(), value.isActive(), value.getReference(), value.getAttempts());
    }
}
