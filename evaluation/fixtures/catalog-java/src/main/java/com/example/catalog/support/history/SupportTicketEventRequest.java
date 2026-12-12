package com.example.catalog.support.history;

public record SupportTicketEventRequest(String note, String reason, long weightGrams) {
}
