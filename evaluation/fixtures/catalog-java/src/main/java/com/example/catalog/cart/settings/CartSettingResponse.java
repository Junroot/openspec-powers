package com.example.catalog.cart.settings;

import java.time.Instant;

public record CartSettingResponse(long id, String status, Instant createdAt, long points, String channel, Long customerId) {

    static CartSettingResponse from(CartSetting value) {
        return new CartSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getChannel(), value.getCustomerId());
    }
}
