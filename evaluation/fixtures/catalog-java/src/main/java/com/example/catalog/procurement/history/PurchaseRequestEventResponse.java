package com.example.catalog.procurement.history;

import java.time.Instant;

public record PurchaseRequestEventResponse(long id, String status, Instant createdAt, String channel, String reason, String locale, String reference, String source) {

    static PurchaseRequestEventResponse from(PurchaseRequestEvent value) {
        return new PurchaseRequestEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getReason(), value.getLocale(), value.getReference(), value.getSource());
    }
}
