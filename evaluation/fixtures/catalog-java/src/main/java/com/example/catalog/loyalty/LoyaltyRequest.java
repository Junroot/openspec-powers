package com.example.catalog.loyalty;

public record LoyaltyRequest(long points, long amountCents, String locale, int attempts) {
}
