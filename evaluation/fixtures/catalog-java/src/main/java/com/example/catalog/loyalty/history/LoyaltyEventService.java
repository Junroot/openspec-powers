package com.example.catalog.loyalty.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoyaltyEventService {

    private final LoyaltyEventRepository loyaltyEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public LoyaltyEventService(LoyaltyEventRepository loyaltyEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.loyaltyEventRepository = loyaltyEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public LoyaltyEventResponse create(LoyaltyEventRequest request) {
        return LoyaltyEventResponse.from(loyaltyEventRepository.save(new LoyaltyEvent(request.title(), request.note(), request.reference(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public LoyaltyEventResponse get(long id) {
        return LoyaltyEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<LoyaltyEventResponse> list() {
        return loyaltyEventRepository.findAll().stream().map(LoyaltyEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LoyaltyEventResponse> recent(int limit) {
        return loyaltyEventRepository.findAll().stream()
                .sorted(Comparator.comparing(LoyaltyEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(LoyaltyEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(61));
        return (int) loyaltyEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public LoyaltyEventItemView itemView(long id) {
        LoyaltyEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new LoyaltyEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public LoyaltyEventPriceView priceView(long id) {
        LoyaltyEvent value = find(id);
        if (value.getItemId() == null) {
            return new LoyaltyEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new LoyaltyEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private LoyaltyEvent find(long id) {
        return loyaltyEventRepository.findById(id).orElseThrow(() -> new NotFoundException("LoyaltyEvent", id));
    }
}
