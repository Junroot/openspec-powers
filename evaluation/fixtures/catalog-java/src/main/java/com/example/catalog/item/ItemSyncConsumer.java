package com.example.catalog.item;

import java.time.Instant;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ItemSyncConsumer {

    private final ItemRepository itemRepository;

    public ItemSyncConsumer(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @KafkaListener(topics = "item-sync")
    public void onItemSynced(ItemSyncMessage message) {
        Item item = itemRepository.findById(message.itemId())
                .orElseGet(() -> new Item(message.itemId(), message.name(), message.priceCents(), Instant.now()));
        item.change(message.name(), message.priceCents(), Instant.now());
        itemRepository.save(item);
    }
}
