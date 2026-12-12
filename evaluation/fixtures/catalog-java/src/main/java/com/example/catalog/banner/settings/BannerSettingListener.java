package com.example.catalog.banner.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BannerSettingListener {

    private final BannerSettingService bannerSettingService;

    public BannerSettingListener(BannerSettingService bannerSettingService) {
        this.bannerSettingService = bannerSettingService;
    }

    @KafkaListener(topics = "banners-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        bannerSettingService.recordEvent(payload);
    }
}
