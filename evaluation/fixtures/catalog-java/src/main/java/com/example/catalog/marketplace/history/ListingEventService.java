package com.example.catalog.marketplace.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListingEventService {

    private final ListingEventRepository listingEventRepository;
    private final ItemRepository itemRepository;

    public ListingEventService(ListingEventRepository listingEventRepository, ItemRepository itemRepository) {
        this.listingEventRepository = listingEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ListingEventResponse create(ListingEventRequest request) {
        return ListingEventResponse.from(listingEventRepository.save(new ListingEvent(request.points(), request.quantity(), request.priority(), request.region(), request.reason(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ListingEventResponse get(long id) {
        return ListingEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ListingEventResponse> list() {
        return listingEventRepository.findAll().stream().map(ListingEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return listingEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(ListingEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) listingEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public ListingEventResponse recordEvent(String payload) {
        return ListingEventResponse.from(listingEventRepository.save(ListingEvent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public ListingEventItemView itemView(long id) {
        ListingEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ListingEventItemView(id, value.getItemId(), itemName);
    }

    private ListingEvent find(long id) {
        return listingEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ListingEvent", id));
    }
}
