package com.example.catalog.tax.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TaxRateEventListener {

    private final TaxRateEventService taxRateEventService;

    public TaxRateEventListener(TaxRateEventService taxRateEventService) {
        this.taxRateEventService = taxRateEventService;
    }

    @KafkaListener(topics = "tax-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        taxRateEventService.recordEvent(payload);
    }
}
