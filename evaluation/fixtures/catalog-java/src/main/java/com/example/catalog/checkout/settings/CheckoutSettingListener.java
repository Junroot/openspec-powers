package com.example.catalog.checkout.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CheckoutSettingListener {

    private final CheckoutSettingService checkoutSettingService;

    public CheckoutSettingListener(CheckoutSettingService checkoutSettingService) {
        this.checkoutSettingService = checkoutSettingService;
    }

    @KafkaListener(topics = "checkout-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        checkoutSettingService.recordEvent(payload);
    }
}
