package com.example.catalog.loyalty.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loyalty/history")
public class LoyaltyEventController {

    private final LoyaltyEventService loyaltyEventService;
    private final LoyaltyEventCatalogStats loyaltyEventCatalogStats;

    public LoyaltyEventController(LoyaltyEventService loyaltyEventService, LoyaltyEventCatalogStats loyaltyEventCatalogStats) {
        this.loyaltyEventService = loyaltyEventService;
        this.loyaltyEventCatalogStats = loyaltyEventCatalogStats;
    }

    @GetMapping
    public List<LoyaltyEventResponse> list() {
        return loyaltyEventService.list();
    }

    @GetMapping("/{id}")
    public LoyaltyEventResponse get(@PathVariable long id) {
        return loyaltyEventService.get(id);
    }

    @PostMapping
    public LoyaltyEventResponse create(@RequestBody LoyaltyEventRequest request) {
        return loyaltyEventService.create(request);
    }

    @GetMapping("/recent")
    public List<LoyaltyEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return loyaltyEventService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public LoyaltyEventItemView item(@PathVariable long id) {
        return loyaltyEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public LoyaltyEventPriceView price(@PathVariable long id) {
        return loyaltyEventService.priceView(id);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return loyaltyEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
