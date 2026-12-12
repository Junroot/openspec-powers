package com.example.catalog.survey.history;

import java.time.Instant;

public record SurveyEventResponse(long id, String status, Instant createdAt, String note, int quantity, int priority, boolean active, String locale, Long itemId) {

    static SurveyEventResponse from(SurveyEvent value) {
        return new SurveyEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getQuantity(), value.getPriority(), value.isActive(), value.getLocale(), value.getItemId());
    }
}
