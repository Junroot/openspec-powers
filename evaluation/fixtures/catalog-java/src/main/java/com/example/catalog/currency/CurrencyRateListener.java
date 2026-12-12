package com.example.catalog.currency;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CurrencyRateListener {

    private final CurrencyRateService currencyRateService;

    public CurrencyRateListener(CurrencyRateService currencyRateService) {
        this.currencyRateService = currencyRateService;
    }

    @KafkaListener(topics = "currency-rates-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        currencyRateService.recordEvent(payload);
    }
}
