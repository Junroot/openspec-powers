package com.example.catalog.item;

import com.example.catalog.common.web.NotFoundException;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public ItemResponse get(long id) {
        return ItemResponse.from(find(id));
    }

    @Transactional
    public ItemResponse update(long id, String name, long priceCents) {
        Item item = find(id);
        item.change(name, priceCents, Instant.now());
        return ItemResponse.from(itemRepository.save(item));
    }

    private Item find(long id) {
        return itemRepository.findById(id).orElseThrow(() -> new NotFoundException("Item", id));
    }
}
