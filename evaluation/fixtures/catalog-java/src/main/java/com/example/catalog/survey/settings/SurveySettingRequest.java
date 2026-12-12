package com.example.catalog.survey.settings;

public record SurveySettingRequest(String reason, boolean active, String reference, int attempts) {
}
