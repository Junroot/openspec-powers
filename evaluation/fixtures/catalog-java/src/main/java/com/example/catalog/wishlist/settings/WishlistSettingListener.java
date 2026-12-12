package com.example.catalog.wishlist.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class WishlistSettingListener {

    private final WishlistSettingService wishlistSettingService;

    public WishlistSettingListener(WishlistSettingService wishlistSettingService) {
        this.wishlistSettingService = wishlistSettingService;
    }

    @KafkaListener(topics = "wishlists-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        wishlistSettingService.recordEvent(payload);
    }
}
