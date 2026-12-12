package com.example.catalog.partner.history;

import java.time.Instant;

public record PartnerEventResponse(long id, String status, Instant createdAt, String note, String reason, long amountCents, Long itemId) {

    static PartnerEventResponse from(PartnerEvent value) {
        return new PartnerEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getReason(), value.getAmountCents(), value.getItemId());
    }
}
