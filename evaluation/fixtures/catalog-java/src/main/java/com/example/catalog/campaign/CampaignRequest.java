package com.example.catalog.campaign;

public record CampaignRequest(String note, String reason, boolean active, String locale, long weightGrams) {
}
