package com.example.catalog.referral.settings;

public record ReferralSettingRequest(int priority, boolean active, String locale, Long itemId) {
}
