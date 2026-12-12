package com.example.catalog.support;

import java.time.Instant;

public record SupportTicketResponse(long id, String status, Instant createdAt, String note, int quantity, String region, long amountCents, Long itemId) {

    static SupportTicketResponse from(SupportTicket value) {
        return new SupportTicketResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getQuantity(), value.getRegion(), value.getAmountCents(), value.getItemId());
    }
}
