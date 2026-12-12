package com.example.catalog.procurement.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/procurement/history")
public class PurchaseRequestEventController {

    private final PurchaseRequestEventService purchaseRequestEventService;
    private final PurchaseRequestEventCatalogStats purchaseRequestEventCatalogStats;

    public PurchaseRequestEventController(PurchaseRequestEventService purchaseRequestEventService, PurchaseRequestEventCatalogStats purchaseRequestEventCatalogStats) {
        this.purchaseRequestEventService = purchaseRequestEventService;
        this.purchaseRequestEventCatalogStats = purchaseRequestEventCatalogStats;
    }

    @GetMapping
    public List<PurchaseRequestEventResponse> list() {
        return purchaseRequestEventService.list();
    }

    @GetMapping("/{id}")
    public PurchaseRequestEventResponse get(@PathVariable long id) {
        return purchaseRequestEventService.get(id);
    }

    @PostMapping
    public PurchaseRequestEventResponse create(@RequestBody PurchaseRequestEventRequest request) {
        return purchaseRequestEventService.create(request);
    }

    @GetMapping("/recent")
    public List<PurchaseRequestEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return purchaseRequestEventService.recent(limit);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return purchaseRequestEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
