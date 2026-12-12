package com.example.catalog.faq.history;

public record FaqEntryEventRequest(String note, int rating, long points, String region) {
}
