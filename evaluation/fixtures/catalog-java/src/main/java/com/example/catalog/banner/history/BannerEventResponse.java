package com.example.catalog.banner.history;

import java.time.Instant;

public record BannerEventResponse(long id, String status, Instant createdAt, String note, long points, String channel) {

    static BannerEventResponse from(BannerEvent value) {
        return new BannerEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getPoints(), value.getChannel());
    }
}
