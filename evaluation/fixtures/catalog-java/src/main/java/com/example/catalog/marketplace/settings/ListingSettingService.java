package com.example.catalog.marketplace.settings;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListingSettingService {

    private final ListingSettingRepository listingSettingRepository;
    private final ItemRepository itemRepository;

    public ListingSettingService(ListingSettingRepository listingSettingRepository, ItemRepository itemRepository) {
        this.listingSettingRepository = listingSettingRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ListingSettingResponse create(ListingSettingRequest request) {
        return ListingSettingResponse.from(listingSettingRepository.save(new ListingSetting(request.note(), request.channel(), request.region(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ListingSettingResponse get(long id) {
        return ListingSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ListingSettingResponse> list() {
        return listingSettingRepository.findAll().stream().map(ListingSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ListingSetting> old = listingSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        listingSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(177);
    }

    @Transactional(readOnly = true)
    public ListingSettingItemView itemView(long id) {
        ListingSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ListingSettingItemView(id, value.getItemId(), itemName);
    }

    private ListingSetting find(long id) {
        return listingSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("ListingSetting", id));
    }
}
