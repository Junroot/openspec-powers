package com.example.catalog.affiliate;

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
public class AffiliateService {

    private final AffiliateRepository affiliateRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public AffiliateService(AffiliateRepository affiliateRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.affiliateRepository = affiliateRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public AffiliateResponse create(AffiliateRequest request) {
        return AffiliateResponse.from(affiliateRepository.save(new Affiliate(request.rating(), request.reason(), request.active(), request.locale(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public AffiliateResponse get(long id) {
        return AffiliateResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AffiliateResponse> list() {
        return affiliateRepository.findAll().stream().map(AffiliateResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AffiliateResponse> recent(int limit) {
        return affiliateRepository.findAll().stream()
                .sorted(Comparator.comparing(Affiliate::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(AffiliateResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(154));
        return (int) affiliateRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public AffiliateItemView itemView(long id) {
        Affiliate value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new AffiliateItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public AffiliatePriceView priceView(long id) {
        Affiliate value = find(id);
        if (value.getItemId() == null) {
            return new AffiliatePriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new AffiliatePriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private Affiliate find(long id) {
        return affiliateRepository.findById(id).orElseThrow(() -> new NotFoundException("Affiliate", id));
    }
}
