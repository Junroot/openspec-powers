package com.example.catalog.referral.history;

public record ReferralEventRequest(String label, String reason, boolean active, long weightGrams, Long itemId) {
}
