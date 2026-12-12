package com.example.catalog.waitlist;

public record WaitlistRequest(long points, long amountCents, Long customerId, boolean active, long weightGrams) {
}
