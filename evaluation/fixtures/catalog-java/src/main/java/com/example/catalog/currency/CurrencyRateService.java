package com.example.catalog.currency;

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
public class CurrencyRateService {

    private final CurrencyRateRepository currencyRateRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public CurrencyRateService(CurrencyRateRepository currencyRateRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.currencyRateRepository = currencyRateRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public CurrencyRateResponse create(CurrencyRateRequest request) {
        return CurrencyRateResponse.from(currencyRateRepository.save(new CurrencyRate(request.quantity(), request.priority(), request.locale(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public CurrencyRateResponse get(long id) {
        return CurrencyRateResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CurrencyRateResponse> list() {
        return currencyRateRepository.findAll().stream().map(CurrencyRateResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return currencyRateRepository.findAll().stream()
                .collect(Collectors.groupingBy(CurrencyRate::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) currencyRateRepository.countByStatus("OPEN");
    }

    @Transactional
    public CurrencyRateResponse recordEvent(String payload) {
        return CurrencyRateResponse.from(currencyRateRepository.save(CurrencyRate.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public CurrencyRateItemView itemView(long id) {
        CurrencyRate value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new CurrencyRateItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public CurrencyRatePriceView priceView(long id) {
        CurrencyRate value = find(id);
        if (value.getItemId() == null) {
            return new CurrencyRatePriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new CurrencyRatePriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private CurrencyRate find(long id) {
        return currencyRateRepository.findById(id).orElseThrow(() -> new NotFoundException("CurrencyRate", id));
    }
}
