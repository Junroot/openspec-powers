package com.example.catalog.membership.history;

import java.time.Instant;

public record MembershipEventResponse(long id, String status, Instant createdAt, String title, long points, int quantity, String channel, String reason) {

    static MembershipEventResponse from(MembershipEvent value) {
        return new MembershipEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getPoints(), value.getQuantity(), value.getChannel(), value.getReason());
    }
}
