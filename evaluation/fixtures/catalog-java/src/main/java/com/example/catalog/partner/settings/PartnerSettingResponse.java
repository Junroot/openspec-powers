package com.example.catalog.partner.settings;

import java.time.Instant;

public record PartnerSettingResponse(long id, String status, Instant createdAt, String note, int quantity, long amountCents, boolean active, String reference) {

    static PartnerSettingResponse from(PartnerSetting value) {
        return new PartnerSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getQuantity(), value.getAmountCents(), value.isActive(), value.getReference());
    }
}
