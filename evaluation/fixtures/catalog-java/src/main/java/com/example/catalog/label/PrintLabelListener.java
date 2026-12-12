package com.example.catalog.label;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PrintLabelListener {

    private final PrintLabelService printLabelService;

    public PrintLabelListener(PrintLabelService printLabelService) {
        this.printLabelService = printLabelService;
    }

    @KafkaListener(topics = "labels-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        printLabelService.recordEvent(payload);
    }
}
