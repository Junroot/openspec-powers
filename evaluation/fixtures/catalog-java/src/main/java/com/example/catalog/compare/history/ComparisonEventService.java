package com.example.catalog.compare.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComparisonEventService {

    private final ComparisonEventRepository comparisonEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public ComparisonEventService(ComparisonEventRepository comparisonEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.comparisonEventRepository = comparisonEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public ComparisonEventResponse create(ComparisonEventRequest request) {
        return ComparisonEventResponse.from(comparisonEventRepository.save(new ComparisonEvent(request.channel(), request.reason(), request.amountCents(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ComparisonEventResponse get(long id) {
        return ComparisonEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ComparisonEventResponse> list() {
        return comparisonEventRepository.findAll().stream().map(ComparisonEventResponse::from).toList();
    }

    @Transactional
    public ComparisonEventResponse close(long id) {
        ComparisonEvent value = find(id);
        value.close();
        return ComparisonEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<ComparisonEventResponse> byStatus(String status) {
        return comparisonEventRepository.findByStatus(status).stream().map(ComparisonEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(92));
        int closed = 0;
        for (ComparisonEvent value : comparisonEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public ComparisonEventItemView itemView(long id) {
        ComparisonEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ComparisonEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public ComparisonEventPriceView priceView(long id) {
        ComparisonEvent value = find(id);
        if (value.getItemId() == null) {
            return new ComparisonEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new ComparisonEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private ComparisonEvent find(long id) {
        return comparisonEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ComparisonEvent", id));
    }
}
