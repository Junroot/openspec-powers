package com.example.catalog.procurement.settings;

public record PurchaseRequestSettingRequest(Long customerId, String locale, String reference, String source, Long itemId) {
}
