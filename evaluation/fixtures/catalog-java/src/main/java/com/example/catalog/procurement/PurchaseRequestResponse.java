package com.example.catalog.procurement;

import java.time.Instant;

public record PurchaseRequestResponse(long id, String status, Instant createdAt, String note, long points, long amountCents) {

    static PurchaseRequestResponse from(PurchaseRequest value) {
        return new PurchaseRequestResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getPoints(), value.getAmountCents());
    }
}
