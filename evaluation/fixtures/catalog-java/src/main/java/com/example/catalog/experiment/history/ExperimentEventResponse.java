package com.example.catalog.experiment.history;

import java.time.Instant;

public record ExperimentEventResponse(long id, String status, Instant createdAt, String title, int rating, String label, String locale, int attempts) {

    static ExperimentEventResponse from(ExperimentEvent value) {
        return new ExperimentEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRating(), value.getLabel(), value.getLocale(), value.getAttempts());
    }
}
