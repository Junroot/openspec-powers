package com.example.catalog.item;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public ItemService(ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional(readOnly = true)
    public ItemResponse get(long id) {
        return toResponse(find(id));
    }

    @Transactional
    public ItemResponse update(long id, String name, long priceCents) {
        Item item = find(id);
        item.change(name, priceCents, Instant.now());
        return toResponse(itemRepository.save(item));
    }

    private ItemResponse toResponse(Item item) {
        return ItemResponse.from(item, shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private Item find(long id) {
        return itemRepository.findById(id).orElseThrow(() -> new NotFoundException("Item", id));
    }
}
