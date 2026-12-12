package com.example.catalog.partner.history;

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
public class PartnerEventService {

    private final PartnerEventRepository partnerEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public PartnerEventService(PartnerEventRepository partnerEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.partnerEventRepository = partnerEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public PartnerEventResponse create(PartnerEventRequest request) {
        return PartnerEventResponse.from(partnerEventRepository.save(new PartnerEvent(request.note(), request.reason(), request.amountCents(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public PartnerEventResponse get(long id) {
        return PartnerEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PartnerEventResponse> list() {
        return partnerEventRepository.findAll().stream().map(PartnerEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<PartnerEvent> old = partnerEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        partnerEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(180);
    }

    @Transactional(readOnly = true)
    public PartnerEventItemView itemView(long id) {
        PartnerEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new PartnerEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public PartnerEventPriceView priceView(long id) {
        PartnerEvent value = find(id);
        if (value.getItemId() == null) {
            return new PartnerEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new PartnerEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private PartnerEvent find(long id) {
        return partnerEventRepository.findById(id).orElseThrow(() -> new NotFoundException("PartnerEvent", id));
    }
}
