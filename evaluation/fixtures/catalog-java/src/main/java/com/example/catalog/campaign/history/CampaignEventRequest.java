package com.example.catalog.campaign.history;

public record CampaignEventRequest(String label, String locale, int attempts, long weightGrams) {
}
