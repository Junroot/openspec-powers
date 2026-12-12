package com.example.catalog.featureflag.settings;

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
public class FeatureFlagSettingService {

    private final FeatureFlagSettingRepository featureFlagSettingRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public FeatureFlagSettingService(FeatureFlagSettingRepository featureFlagSettingRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.featureFlagSettingRepository = featureFlagSettingRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public FeatureFlagSettingResponse create(FeatureFlagSettingRequest request) {
        return FeatureFlagSettingResponse.from(featureFlagSettingRepository.save(new FeatureFlagSetting(request.note(), request.quantity(), request.region(), request.reference(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public FeatureFlagSettingResponse get(long id) {
        return FeatureFlagSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FeatureFlagSettingResponse> list() {
        return featureFlagSettingRepository.findAll().stream().map(FeatureFlagSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<FeatureFlagSetting> old = featureFlagSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        featureFlagSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(54);
    }

    @Transactional(readOnly = true)
    public FeatureFlagSettingItemView itemView(long id) {
        FeatureFlagSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new FeatureFlagSettingItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public FeatureFlagSettingPriceView priceView(long id) {
        FeatureFlagSetting value = find(id);
        if (value.getItemId() == null) {
            return new FeatureFlagSettingPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new FeatureFlagSettingPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private FeatureFlagSetting find(long id) {
        return featureFlagSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("FeatureFlagSetting", id));
    }
}
