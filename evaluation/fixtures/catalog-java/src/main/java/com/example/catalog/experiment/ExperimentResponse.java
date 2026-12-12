package com.example.catalog.experiment;

import java.time.Instant;

public record ExperimentResponse(long id, String status, Instant createdAt, long points, String channel, boolean active) {

    static ExperimentResponse from(Experiment value) {
        return new ExperimentResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getChannel(), value.isActive());
    }
}
