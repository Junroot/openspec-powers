package com.example.catalog.partner.history;

public record PartnerEventRequest(String note, String reason, long amountCents, Long itemId) {
}
