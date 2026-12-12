package com.example.catalog.experiment.settings;

public record ExperimentSettingRequest(long points, int priority, String reason, boolean active) {
}
