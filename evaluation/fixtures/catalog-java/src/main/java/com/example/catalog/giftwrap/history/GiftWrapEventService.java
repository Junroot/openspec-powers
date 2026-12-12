package com.example.catalog.giftwrap.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftWrapEventService {

    private final GiftWrapEventRepository giftWrapEventRepository;
    private final ItemRepository itemRepository;

    public GiftWrapEventService(GiftWrapEventRepository giftWrapEventRepository, ItemRepository itemRepository) {
        this.giftWrapEventRepository = giftWrapEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public GiftWrapEventResponse create(GiftWrapEventRequest request) {
        return GiftWrapEventResponse.from(giftWrapEventRepository.save(new GiftWrapEvent(request.note(), request.priority(), request.customerId(), request.attempts(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public GiftWrapEventResponse get(long id) {
        return GiftWrapEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<GiftWrapEventResponse> list() {
        return giftWrapEventRepository.findAll().stream().map(GiftWrapEventResponse::from).toList();
    }

    @Transactional
    public GiftWrapEventResponse close(long id) {
        GiftWrapEvent value = find(id);
        value.close();
        return GiftWrapEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<GiftWrapEventResponse> byStatus(String status) {
        return giftWrapEventRepository.findByStatus(status).stream().map(GiftWrapEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(130));
        int closed = 0;
        for (GiftWrapEvent value : giftWrapEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public GiftWrapEventItemView itemView(long id) {
        GiftWrapEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new GiftWrapEventItemView(id, value.getItemId(), itemName);
    }

    private GiftWrapEvent find(long id) {
        return giftWrapEventRepository.findById(id).orElseThrow(() -> new NotFoundException("GiftWrapEvent", id));
    }
}
