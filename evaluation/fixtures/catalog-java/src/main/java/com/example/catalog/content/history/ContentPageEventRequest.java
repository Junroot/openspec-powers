package com.example.catalog.content.history;

public record ContentPageEventRequest(int rating, String channel, String region, Long customerId, boolean active) {
}
