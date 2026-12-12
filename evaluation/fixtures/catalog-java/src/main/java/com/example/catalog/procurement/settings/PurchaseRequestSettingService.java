package com.example.catalog.procurement.settings;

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
public class PurchaseRequestSettingService {

    private final PurchaseRequestSettingRepository purchaseRequestSettingRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public PurchaseRequestSettingService(PurchaseRequestSettingRepository purchaseRequestSettingRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.purchaseRequestSettingRepository = purchaseRequestSettingRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public PurchaseRequestSettingResponse create(PurchaseRequestSettingRequest request) {
        return PurchaseRequestSettingResponse.from(purchaseRequestSettingRepository.save(new PurchaseRequestSetting(request.customerId(), request.locale(), request.reference(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public PurchaseRequestSettingResponse get(long id) {
        return PurchaseRequestSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestSettingResponse> list() {
        return purchaseRequestSettingRepository.findAll().stream().map(PurchaseRequestSettingResponse::from).toList();
    }

    @Transactional
    public PurchaseRequestSettingResponse close(long id) {
        PurchaseRequestSetting value = find(id);
        value.close();
        return PurchaseRequestSettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestSettingResponse> byStatus(String status) {
        return purchaseRequestSettingRepository.findByStatus(status).stream().map(PurchaseRequestSettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(113));
        int closed = 0;
        for (PurchaseRequestSetting value : purchaseRequestSettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public PurchaseRequestSettingItemView itemView(long id) {
        PurchaseRequestSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new PurchaseRequestSettingItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public PurchaseRequestSettingPriceView priceView(long id) {
        PurchaseRequestSetting value = find(id);
        if (value.getItemId() == null) {
            return new PurchaseRequestSettingPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new PurchaseRequestSettingPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private PurchaseRequestSetting find(long id) {
        return purchaseRequestSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("PurchaseRequestSetting", id));
    }
}
