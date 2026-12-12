package com.example.catalog.payment;

import java.time.Instant;

public record PaymentResponse(long id, String status, Instant createdAt, String note, String reason, long amountCents, boolean active) {

    static PaymentResponse from(Payment value) {
        return new PaymentResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getReason(), value.getAmountCents(), value.isActive());
    }
}
