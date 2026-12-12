package com.example.catalog.tax.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaxRateEventService {

    private final TaxRateEventRepository taxRateEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public TaxRateEventService(TaxRateEventRepository taxRateEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.taxRateEventRepository = taxRateEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public TaxRateEventResponse create(TaxRateEventRequest request) {
        return TaxRateEventResponse.from(taxRateEventRepository.save(new TaxRateEvent(request.note(), request.reason(), request.active(), request.reference(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public TaxRateEventResponse get(long id) {
        return TaxRateEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TaxRateEventResponse> list() {
        return taxRateEventRepository.findAll().stream().map(TaxRateEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return taxRateEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(TaxRateEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) taxRateEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public TaxRateEventResponse recordEvent(String payload) {
        return TaxRateEventResponse.from(taxRateEventRepository.save(TaxRateEvent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public TaxRateEventItemView itemView(long id) {
        TaxRateEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new TaxRateEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public TaxRateEventPriceView priceView(long id) {
        TaxRateEvent value = find(id);
        if (value.getItemId() == null) {
            return new TaxRateEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new TaxRateEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private TaxRateEvent find(long id) {
        return taxRateEventRepository.findById(id).orElseThrow(() -> new NotFoundException("TaxRateEvent", id));
    }
}
