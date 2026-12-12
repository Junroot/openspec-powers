package com.example.catalog.pricing;

public record QuoteResponse(long unitPriceCents, int quantity, int discountPercent, long totalCents) {
}
