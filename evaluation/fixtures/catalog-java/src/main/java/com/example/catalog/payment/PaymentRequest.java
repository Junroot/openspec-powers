package com.example.catalog.payment;

public record PaymentRequest(String note, String reason, long amountCents, boolean active) {
}
