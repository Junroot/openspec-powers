package com.example.catalog.survey.history;

public record SurveyEventRequest(String note, int quantity, int priority, boolean active, String locale, Long itemId) {
}
