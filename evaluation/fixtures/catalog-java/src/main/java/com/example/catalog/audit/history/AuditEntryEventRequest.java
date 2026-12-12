package com.example.catalog.audit.history;

public record AuditEntryEventRequest(String title, int quantity, String reason, String reference, String source) {
}
