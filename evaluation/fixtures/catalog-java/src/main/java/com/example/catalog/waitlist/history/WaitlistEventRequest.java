package com.example.catalog.waitlist.history;

public record WaitlistEventRequest(int quantity, Long customerId, String locale, String reference) {
}
