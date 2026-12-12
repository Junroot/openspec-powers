package com.example.catalog.partner.settings;

public record PartnerSettingRequest(String note, int quantity, long amountCents, boolean active, String reference) {
}
