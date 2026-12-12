package com.example.catalog.referral.settings;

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
public class ReferralSettingService {

    private final ReferralSettingRepository referralSettingRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public ReferralSettingService(ReferralSettingRepository referralSettingRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.referralSettingRepository = referralSettingRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public ReferralSettingResponse create(ReferralSettingRequest request) {
        return ReferralSettingResponse.from(referralSettingRepository.save(new ReferralSetting(request.priority(), request.active(), request.locale(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ReferralSettingResponse get(long id) {
        return ReferralSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReferralSettingResponse> list() {
        return referralSettingRepository.findAll().stream().map(ReferralSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return referralSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(ReferralSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) referralSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public ReferralSettingResponse recordEvent(String payload) {
        return ReferralSettingResponse.from(referralSettingRepository.save(ReferralSetting.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public ReferralSettingItemView itemView(long id) {
        ReferralSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ReferralSettingItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public ReferralSettingPriceView priceView(long id) {
        ReferralSetting value = find(id);
        if (value.getItemId() == null) {
            return new ReferralSettingPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new ReferralSettingPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private ReferralSetting find(long id) {
        return referralSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("ReferralSetting", id));
    }
}
