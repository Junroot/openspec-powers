package com.example.catalog.support.history;

import java.time.Instant;

public record SupportTicketEventResponse(long id, String status, Instant createdAt, String note, String reason, long weightGrams) {

    static SupportTicketEventResponse from(SupportTicketEvent value) {
        return new SupportTicketEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getReason(), value.getWeightGrams());
    }
}
