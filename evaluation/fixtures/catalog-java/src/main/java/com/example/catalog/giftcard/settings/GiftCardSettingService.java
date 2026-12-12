package com.example.catalog.giftcard.settings;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftCardSettingService {

    private final GiftCardSettingRepository giftCardSettingRepository;
    private final ItemRepository itemRepository;

    public GiftCardSettingService(GiftCardSettingRepository giftCardSettingRepository, ItemRepository itemRepository) {
        this.giftCardSettingRepository = giftCardSettingRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public GiftCardSettingResponse create(GiftCardSettingRequest request) {
        return GiftCardSettingResponse.from(giftCardSettingRepository.save(new GiftCardSetting(request.points(), request.quantity(), request.label(), request.amountCents(), request.active(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public GiftCardSettingResponse get(long id) {
        return GiftCardSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<GiftCardSettingResponse> list() {
        return giftCardSettingRepository.findAll().stream().map(GiftCardSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<GiftCardSetting> old = giftCardSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        giftCardSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(95);
    }

    @Transactional(readOnly = true)
    public GiftCardSettingItemView itemView(long id) {
        GiftCardSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new GiftCardSettingItemView(id, value.getItemId(), itemName);
    }

    private GiftCardSetting find(long id) {
        return giftCardSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("GiftCardSetting", id));
    }
}
