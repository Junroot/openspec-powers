package com.example.catalog.tax.settings;

public record TaxRateSettingRequest(String title, long amountCents, String reference) {
}
