package com.example.catalog.localization.history;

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
public class TranslationEventService {

    private final TranslationEventRepository translationEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public TranslationEventService(TranslationEventRepository translationEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.translationEventRepository = translationEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public TranslationEventResponse create(TranslationEventRequest request) {
        return TranslationEventResponse.from(translationEventRepository.save(new TranslationEvent(request.note(), request.reference(), request.source(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public TranslationEventResponse get(long id) {
        return TranslationEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TranslationEventResponse> list() {
        return translationEventRepository.findAll().stream().map(TranslationEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TranslationEventResponse> recent(int limit) {
        return translationEventRepository.findAll().stream()
                .sorted(Comparator.comparing(TranslationEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(TranslationEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(10));
        return (int) translationEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public TranslationEventItemView itemView(long id) {
        TranslationEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new TranslationEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public TranslationEventPriceView priceView(long id) {
        TranslationEvent value = find(id);
        if (value.getItemId() == null) {
            return new TranslationEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new TranslationEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private TranslationEvent find(long id) {
        return translationEventRepository.findById(id).orElseThrow(() -> new NotFoundException("TranslationEvent", id));
    }
}
