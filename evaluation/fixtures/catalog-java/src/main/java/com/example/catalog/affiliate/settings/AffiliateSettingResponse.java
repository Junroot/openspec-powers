package com.example.catalog.affiliate.settings;

import java.time.Instant;

public record AffiliateSettingResponse(long id, String status, Instant createdAt, String label, String source, long weightGrams) {

    static AffiliateSettingResponse from(AffiliateSetting value) {
        return new AffiliateSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getSource(), value.getWeightGrams());
    }
}
