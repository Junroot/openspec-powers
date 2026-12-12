package com.example.catalog.review.settings;

public record ReviewSettingRequest(int rating, int quantity, long amountCents, String locale) {
}
