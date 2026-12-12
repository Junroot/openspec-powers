package com.example.catalog.membership.settings;

import java.time.Instant;

public record MembershipSettingResponse(long id, String status, Instant createdAt, int quantity, long amountCents, Long customerId, boolean active) {

    static MembershipSettingResponse from(MembershipSetting value) {
        return new MembershipSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getAmountCents(), value.getCustomerId(), value.isActive());
    }
}
