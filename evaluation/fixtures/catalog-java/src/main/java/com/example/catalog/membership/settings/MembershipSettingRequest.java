package com.example.catalog.membership.settings;

public record MembershipSettingRequest(int quantity, long amountCents, Long customerId, boolean active) {
}
