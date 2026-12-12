package com.example.catalog.faq;

public record FaqEntryRequest(int rating, long points, long amountCents, int attempts, long weightGrams) {
}
