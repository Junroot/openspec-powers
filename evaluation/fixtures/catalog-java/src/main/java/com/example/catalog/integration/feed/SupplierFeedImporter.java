package com.example.catalog.integration.feed;

import com.example.catalog.item.ItemRepository;
import java.time.Instant;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SupplierFeedImporter {

    private final ItemRepository itemRepository;
    private final FeedStats feedStats;

    public SupplierFeedImporter(ItemRepository itemRepository, FeedStats feedStats) {
        this.itemRepository = itemRepository;
        this.feedStats = feedStats;
    }

    @Transactional
    public void apply(SupplierFeedRecord record) {
        itemRepository.findById(record.itemId()).ifPresentOrElse(item -> {
            item.change(record.name(), record.priceCents(), Instant.now());
            itemRepository.save(item);
            feedStats.recordApplied();
        }, feedStats::recordSkipped);
    }
}
