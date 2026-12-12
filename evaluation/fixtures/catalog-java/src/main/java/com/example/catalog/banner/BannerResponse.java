package com.example.catalog.banner;

import java.time.Instant;

public record BannerResponse(long id, String status, Instant createdAt, long points, String label, boolean active, int attempts) {

    static BannerResponse from(Banner value) {
        return new BannerResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getLabel(), value.isActive(), value.getAttempts());
    }
}
