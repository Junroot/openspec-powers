package com.example.catalog.wishlist;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class WishlistListener {

    private final WishlistService wishlistService;

    public WishlistListener(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @KafkaListener(topics = "wishlists-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        wishlistService.recordEvent(payload);
    }
}
