package com.example.catalog.survey;

import java.time.Instant;

public record SurveyResponse(long id, String status, Instant createdAt, long points, String channel, String reason) {

    static SurveyResponse from(Survey value) {
        return new SurveyResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getChannel(), value.getReason());
    }
}
