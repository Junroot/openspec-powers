package com.example.catalog.giftwrap;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftWrapService {

    private final GiftWrapRepository giftWrapRepository;
    private final ItemRepository itemRepository;

    public GiftWrapService(GiftWrapRepository giftWrapRepository, ItemRepository itemRepository) {
        this.giftWrapRepository = giftWrapRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public GiftWrapResponse create(GiftWrapRequest request) {
        return GiftWrapResponse.from(giftWrapRepository.save(new GiftWrap(request.rating(), request.channel(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public GiftWrapResponse get(long id) {
        return GiftWrapResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<GiftWrapResponse> list() {
        return giftWrapRepository.findAll().stream().map(GiftWrapResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<GiftWrapResponse> recent(int limit) {
        return giftWrapRepository.findAll().stream()
                .sorted(Comparator.comparing(GiftWrap::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(GiftWrapResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(131));
        return (int) giftWrapRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public GiftWrapItemView itemView(long id) {
        GiftWrap value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new GiftWrapItemView(id, value.getItemId(), itemName);
    }

    private GiftWrap find(long id) {
        return giftWrapRepository.findById(id).orElseThrow(() -> new NotFoundException("GiftWrap", id));
    }
}
