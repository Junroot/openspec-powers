package com.example.catalog.experiment.settings;

import java.time.Instant;

public record ExperimentSettingResponse(long id, String status, Instant createdAt, long points, int priority, String reason, boolean active) {

    static ExperimentSettingResponse from(ExperimentSetting value) {
        return new ExperimentSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getPriority(), value.getReason(), value.isActive());
    }
}
