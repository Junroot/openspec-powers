package com.example.catalog.procurement.settings;

import java.time.Instant;

public record PurchaseRequestSettingResponse(long id, String status, Instant createdAt, Long customerId, String locale, String reference, String source, Long itemId) {

    static PurchaseRequestSettingResponse from(PurchaseRequestSetting value) {
        return new PurchaseRequestSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getCustomerId(), value.getLocale(), value.getReference(), value.getSource(), value.getItemId());
    }
}
