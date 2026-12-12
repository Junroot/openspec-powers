package com.example.catalog.alert;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockAlertListener {

    private final StockAlertService stockAlertService;

    public StockAlertListener(StockAlertService stockAlertService) {
        this.stockAlertService = stockAlertService;
    }

    @KafkaListener(topics = "alerts-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        stockAlertService.recordEvent(payload);
    }
}
