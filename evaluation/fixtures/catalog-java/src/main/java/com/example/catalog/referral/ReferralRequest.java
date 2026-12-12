package com.example.catalog.referral;

public record ReferralRequest(String title, int rating, String label, int priority, int attempts, Long itemId) {
}
