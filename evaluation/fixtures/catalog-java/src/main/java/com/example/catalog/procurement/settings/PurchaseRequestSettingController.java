package com.example.catalog.procurement.settings;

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
@RequestMapping("/procurement/settings")
public class PurchaseRequestSettingController {

    private final PurchaseRequestSettingService purchaseRequestSettingService;
    private final PurchaseRequestSettingMaintenance purchaseRequestSettingMaintenance;
    private final PurchaseRequestSettingCatalogStats purchaseRequestSettingCatalogStats;

    public PurchaseRequestSettingController(PurchaseRequestSettingService purchaseRequestSettingService, PurchaseRequestSettingMaintenance purchaseRequestSettingMaintenance, PurchaseRequestSettingCatalogStats purchaseRequestSettingCatalogStats) {
        this.purchaseRequestSettingService = purchaseRequestSettingService;
        this.purchaseRequestSettingMaintenance = purchaseRequestSettingMaintenance;
        this.purchaseRequestSettingCatalogStats = purchaseRequestSettingCatalogStats;
    }

    @GetMapping
    public List<PurchaseRequestSettingResponse> list() {
        return purchaseRequestSettingService.list();
    }

    @GetMapping("/{id}")
    public PurchaseRequestSettingResponse get(@PathVariable long id) {
        return purchaseRequestSettingService.get(id);
    }

    @PostMapping
    public PurchaseRequestSettingResponse create(@RequestBody PurchaseRequestSettingRequest request) {
        return purchaseRequestSettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public PurchaseRequestSettingResponse close(@PathVariable long id) {
        return purchaseRequestSettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<PurchaseRequestSettingResponse> byStatus(@RequestParam String status) {
        return purchaseRequestSettingService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public PurchaseRequestSettingItemView item(@PathVariable long id) {
        return purchaseRequestSettingService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public PurchaseRequestSettingPriceView price(@PathVariable long id) {
        return purchaseRequestSettingService.priceView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return purchaseRequestSettingMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return purchaseRequestSettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
