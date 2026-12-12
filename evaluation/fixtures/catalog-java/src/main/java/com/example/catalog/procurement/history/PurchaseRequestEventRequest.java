package com.example.catalog.procurement.history;

public record PurchaseRequestEventRequest(String channel, String reason, String locale, String reference, String source) {
}
