package com.example.catalog.referral.settings;

import java.time.Instant;

public record ReferralSettingResponse(long id, String status, Instant createdAt, int priority, boolean active, String locale, Long itemId) {

    static ReferralSettingResponse from(ReferralSetting value) {
        return new ReferralSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPriority(), value.isActive(), value.getLocale(), value.getItemId());
    }
}
