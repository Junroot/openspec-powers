package com.example.catalog.search.settings;

import java.time.Instant;

public record SearchQuerySettingResponse(long id, String status, Instant createdAt, int rating, String region, String source, long weightGrams, Long itemId) {

    static SearchQuerySettingResponse from(SearchQuerySetting value) {
        return new SearchQuerySettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getRegion(), value.getSource(), value.getWeightGrams(), value.getItemId());
    }
}
