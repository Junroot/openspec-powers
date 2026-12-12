package com.example.catalog.currency.settings;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CurrencyRateSettingListener {

    private final CurrencyRateSettingService currencyRateSettingService;

    public CurrencyRateSettingListener(CurrencyRateSettingService currencyRateSettingService) {
        this.currencyRateSettingService = currencyRateSettingService;
    }

    @KafkaListener(topics = "currency-rates-settings-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        currencyRateSettingService.recordEvent(payload);
    }
}
