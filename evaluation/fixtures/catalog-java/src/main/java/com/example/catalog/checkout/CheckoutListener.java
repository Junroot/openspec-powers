package com.example.catalog.checkout;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CheckoutListener {

    private final CheckoutService checkoutService;

    public CheckoutListener(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @KafkaListener(topics = "checkout-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        checkoutService.recordEvent(payload);
    }
}
