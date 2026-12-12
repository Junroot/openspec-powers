package com.example.catalog.payment.settings;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentSettingService {

    private final PaymentSettingRepository paymentSettingRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public PaymentSettingService(PaymentSettingRepository paymentSettingRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.paymentSettingRepository = paymentSettingRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public PaymentSettingResponse create(PaymentSettingRequest request) {
        return PaymentSettingResponse.from(paymentSettingRepository.save(new PaymentSetting(request.channel(), request.region(), request.reason(), request.locale(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public PaymentSettingResponse get(long id) {
        return PaymentSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PaymentSettingResponse> list() {
        return paymentSettingRepository.findAll().stream().map(PaymentSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentSettingResponse> recent(int limit) {
        return paymentSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(PaymentSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(PaymentSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(42));
        return (int) paymentSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public PaymentSettingItemView itemView(long id) {
        PaymentSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new PaymentSettingItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public PaymentSettingPriceView priceView(long id) {
        PaymentSetting value = find(id);
        if (value.getItemId() == null) {
            return new PaymentSettingPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new PaymentSettingPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private PaymentSetting find(long id) {
        return paymentSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("PaymentSetting", id));
    }
}
