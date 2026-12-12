package com.example.catalog.membership;

import java.time.Instant;

public record MembershipResponse(long id, String status, Instant createdAt, int rating, String reference, int attempts) {

    static MembershipResponse from(Membership value) {
        return new MembershipResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getReference(), value.getAttempts());
    }
}
