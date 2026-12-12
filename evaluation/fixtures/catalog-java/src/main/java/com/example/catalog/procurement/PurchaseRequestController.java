package com.example.catalog.procurement;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/procurement")
public class PurchaseRequestController {

    private final PurchaseRequestService purchaseRequestService;
    private final PurchaseRequestCatalogStats purchaseRequestCatalogStats;

    public PurchaseRequestController(PurchaseRequestService purchaseRequestService, PurchaseRequestCatalogStats purchaseRequestCatalogStats) {
        this.purchaseRequestService = purchaseRequestService;
        this.purchaseRequestCatalogStats = purchaseRequestCatalogStats;
    }

    @GetMapping
    public List<PurchaseRequestResponse> list() {
        return purchaseRequestService.list();
    }

    @GetMapping("/{id}")
    public PurchaseRequestResponse get(@PathVariable long id) {
        return purchaseRequestService.get(id);
    }

    @PostMapping
    public PurchaseRequestResponse create(@RequestBody PurchaseRequestRequest request) {
        return purchaseRequestService.create(request);
    }

    @PatchMapping("/{id}/close")
    public PurchaseRequestResponse close(@PathVariable long id) {
        return purchaseRequestService.close(id);
    }

    @GetMapping("/by-status")
    public List<PurchaseRequestResponse> byStatus(@RequestParam String status) {
        return purchaseRequestService.byStatus(status);
    }

    @GetMapping("/badges/{categoryId}")
    public PurchaseRequestBadge badge(@PathVariable long categoryId) {
        return purchaseRequestService.badge(categoryId);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return purchaseRequestCatalogStats.countItemsFrom(minPriceCents);
    }
}
