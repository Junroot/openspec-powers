package com.example.catalog.giftcard;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftCardService {

    private final GiftCardRepository giftCardRepository;
    private final ItemRepository itemRepository;

    public GiftCardService(GiftCardRepository giftCardRepository, ItemRepository itemRepository) {
        this.giftCardRepository = giftCardRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public GiftCardResponse create(GiftCardRequest request) {
        return GiftCardResponse.from(giftCardRepository.save(new GiftCard(request.title(), request.points(), request.quantity(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public GiftCardResponse get(long id) {
        return GiftCardResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<GiftCardResponse> list() {
        return giftCardRepository.findAll().stream().map(GiftCardResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<GiftCard> old = giftCardRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        giftCardRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(9);
    }

    @Transactional(readOnly = true)
    public GiftCardItemView itemView(long id) {
        GiftCard value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new GiftCardItemView(id, value.getItemId(), itemName);
    }

    private GiftCard find(long id) {
        return giftCardRepository.findById(id).orElseThrow(() -> new NotFoundException("GiftCard", id));
    }
}
