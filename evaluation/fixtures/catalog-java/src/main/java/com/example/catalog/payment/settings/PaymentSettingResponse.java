package com.example.catalog.payment.settings;

import java.time.Instant;

public record PaymentSettingResponse(long id, String status, Instant createdAt, String channel, String region, String reason, String locale, String source, Long itemId) {

    static PaymentSettingResponse from(PaymentSetting value) {
        return new PaymentSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getRegion(), value.getReason(), value.getLocale(), value.getSource(), value.getItemId());
    }
}
