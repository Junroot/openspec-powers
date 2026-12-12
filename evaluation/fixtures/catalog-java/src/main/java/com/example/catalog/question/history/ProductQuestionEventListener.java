package com.example.catalog.question.history;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ProductQuestionEventListener {

    private final ProductQuestionEventService productQuestionEventService;

    public ProductQuestionEventListener(ProductQuestionEventService productQuestionEventService) {
        this.productQuestionEventService = productQuestionEventService;
    }

    @KafkaListener(topics = "questions-history-events",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {
        productQuestionEventService.recordEvent(payload);
    }
}
