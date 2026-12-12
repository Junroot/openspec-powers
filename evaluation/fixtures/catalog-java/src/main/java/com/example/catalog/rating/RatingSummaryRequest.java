package com.example.catalog.rating;

public record RatingSummaryRequest(Long customerId, String locale, String source) {
}
