package com.example.catalog.audit;

public record AuditEntryRequest(String region, Long customerId, String source) {
}
