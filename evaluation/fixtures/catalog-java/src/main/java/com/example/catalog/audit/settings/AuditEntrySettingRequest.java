package com.example.catalog.audit.settings;

public record AuditEntrySettingRequest(int rating, String region, String reason, long weightGrams) {
}
