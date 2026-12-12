package com.example.catalog.delivery.history;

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
public class DeliverySlotEventService {

    private final DeliverySlotEventRepository deliverySlotEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public DeliverySlotEventService(DeliverySlotEventRepository deliverySlotEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.deliverySlotEventRepository = deliverySlotEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public DeliverySlotEventResponse create(DeliverySlotEventRequest request) {
        return DeliverySlotEventResponse.from(deliverySlotEventRepository.save(new DeliverySlotEvent(request.title(), request.rating(), request.quantity(), request.label(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public DeliverySlotEventResponse get(long id) {
        return DeliverySlotEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<DeliverySlotEventResponse> list() {
        return deliverySlotEventRepository.findAll().stream().map(DeliverySlotEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return deliverySlotEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(DeliverySlotEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) deliverySlotEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public DeliverySlotEventResponse recordEvent(String payload) {
        return DeliverySlotEventResponse.from(deliverySlotEventRepository.save(DeliverySlotEvent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public DeliverySlotEventItemView itemView(long id) {
        DeliverySlotEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new DeliverySlotEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public DeliverySlotEventPriceView priceView(long id) {
        DeliverySlotEvent value = find(id);
        if (value.getItemId() == null) {
            return new DeliverySlotEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new DeliverySlotEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private DeliverySlotEvent find(long id) {
        return deliverySlotEventRepository.findById(id).orElseThrow(() -> new NotFoundException("DeliverySlotEvent", id));
    }
}
