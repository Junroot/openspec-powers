package com.example.catalog.returns.settings;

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
public class ReturnRequestSettingService {

    private final ReturnRequestSettingRepository returnRequestSettingRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public ReturnRequestSettingService(ReturnRequestSettingRepository returnRequestSettingRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.returnRequestSettingRepository = returnRequestSettingRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public ReturnRequestSettingResponse create(ReturnRequestSettingRequest request) {
        return ReturnRequestSettingResponse.from(returnRequestSettingRepository.save(new ReturnRequestSetting(request.channel(), request.reason(), request.reference(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ReturnRequestSettingResponse get(long id) {
        return ReturnRequestSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReturnRequestSettingResponse> list() {
        return returnRequestSettingRepository.findAll().stream().map(ReturnRequestSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ReturnRequestSetting> old = returnRequestSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        returnRequestSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(9);
    }

    @Transactional(readOnly = true)
    public ReturnRequestSettingItemView itemView(long id) {
        ReturnRequestSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ReturnRequestSettingItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public ReturnRequestSettingPriceView priceView(long id) {
        ReturnRequestSetting value = find(id);
        if (value.getItemId() == null) {
            return new ReturnRequestSettingPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new ReturnRequestSettingPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private ReturnRequestSetting find(long id) {
        return returnRequestSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("ReturnRequestSetting", id));
    }
}
