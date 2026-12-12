package com.example.catalog.membership.history;

public record MembershipEventRequest(String title, long points, int quantity, String channel, String reason) {
}
