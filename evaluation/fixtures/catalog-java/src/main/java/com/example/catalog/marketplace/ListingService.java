package com.example.catalog.marketplace;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final ItemRepository itemRepository;

    public ListingService(ListingRepository listingRepository, ItemRepository itemRepository) {
        this.listingRepository = listingRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ListingResponse create(ListingRequest request) {
        return ListingResponse.from(listingRepository.save(new Listing(request.title(), request.customerId(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ListingResponse get(long id) {
        return ListingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> list() {
        return listingRepository.findAll().stream().map(ListingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<Listing> old = listingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        listingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(152);
    }

    @Transactional(readOnly = true)
    public ListingItemView itemView(long id) {
        Listing value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ListingItemView(id, value.getItemId(), itemName);
    }

    private Listing find(long id) {
        return listingRepository.findById(id).orElseThrow(() -> new NotFoundException("Listing", id));
    }
}
