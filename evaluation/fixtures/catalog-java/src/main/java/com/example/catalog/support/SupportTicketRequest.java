package com.example.catalog.support;

public record SupportTicketRequest(String note, int quantity, String region, long amountCents, Long itemId) {
}
