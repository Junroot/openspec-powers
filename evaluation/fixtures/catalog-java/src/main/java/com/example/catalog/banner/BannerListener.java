package com.example.catalog.banner;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BannerListener {

    private final BannerService bannerService;

    public BannerListener(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @KafkaListener(topics = "banners-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        bannerService.recordEvent(payload);
    }
}
