package com.example.catalog.integration.feed;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SupplierFeedListener {

    private final SupplierFeedImporter importer;

    public SupplierFeedListener(SupplierFeedImporter importer) {
        this.importer = importer;
    }

    @KafkaListener(topics = "supplier-feed")
    public void onFeed(SupplierFeedRecord record) {
        importer.apply(record);
    }
}
