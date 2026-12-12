package com.example.catalog.giftcard.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftCardEventService {

    private final GiftCardEventRepository giftCardEventRepository;
    private final ItemRepository itemRepository;

    public GiftCardEventService(GiftCardEventRepository giftCardEventRepository, ItemRepository itemRepository) {
        this.giftCardEventRepository = giftCardEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public GiftCardEventResponse create(GiftCardEventRequest request) {
        return GiftCardEventResponse.from(giftCardEventRepository.save(new GiftCardEvent(request.amountCents(), request.source(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public GiftCardEventResponse get(long id) {
        return GiftCardEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<GiftCardEventResponse> list() {
        return giftCardEventRepository.findAll().stream().map(GiftCardEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return giftCardEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(GiftCardEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) giftCardEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public GiftCardEventResponse recordEvent(String payload) {
        return GiftCardEventResponse.from(giftCardEventRepository.save(GiftCardEvent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public GiftCardEventItemView itemView(long id) {
        GiftCardEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new GiftCardEventItemView(id, value.getItemId(), itemName);
    }

    private GiftCardEvent find(long id) {
        return giftCardEventRepository.findById(id).orElseThrow(() -> new NotFoundException("GiftCardEvent", id));
    }
}
