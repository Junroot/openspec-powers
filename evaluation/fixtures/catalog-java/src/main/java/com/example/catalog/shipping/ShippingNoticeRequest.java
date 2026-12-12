package com.example.catalog.shipping;

public record ShippingNoticeRequest(long orderId, String carrier, String customerZone) {
}
